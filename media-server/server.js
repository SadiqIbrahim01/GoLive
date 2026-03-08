/**
 * GoLive Media Server - Adaptive Bitrate Streaming
 * 
 * RTMP ingest server with multi-quality HLS transcoding
 * Supports adaptive bitrate streaming with 5 quality levels
 */

const NodeMediaServer = require('node-media-server');
const axios = require('axios');
const path = require('path');
const Transcoder = require('./utils/transcoder');
const Recorder = require('./utils/recorder');

// Configuration
const config = {
    logType: 3, // 0: error, 1: normal, 2: debug, 3: ffdebug

    rtmp: {
        port: 1935,
        chunk_size: 60000,
        gop_cache: true,
        ping: 30,
        ping_timeout: 60
    },

    http: {
        port: 8000,
        allow_origin: '*',
        mediaroot: './media'
    },

    // Disable default transcoding - we'll do custom multi-quality
    trans: {
        ffmpeg: 'C:/ffmpeg/ffmpeg-8.0.1-essentials_build/bin/ffmpeg.exe', // Update path if needed
        tasks: []
    }
};

// Backend API configuration
const BACKEND_URL = process.env.BACKEND_URL || 'http://localhost:8080';

// Store active transcoders and recorders
const activeTranscoders = new Map();
const activeRecorders = new Map();

// Initialize Node Media Server
const nms = new NodeMediaServer(config);

/**
 * Verify stream key with backend
 */
async function verifyStreamKey(streamKey) {
    try {
        console.log(`🔐 Verifying stream key: ${streamKey}`);

        const response = await axios.post(
            `${BACKEND_URL}/api/v1/webhooks/stream/verify`,
            { streamKey }
        );

        if (response.data.valid) {
            console.log(`✅ Stream key verified: ${streamKey}`);
            return { valid: true, userId: response.data.userId };
        } else {
            console.log(`❌ Invalid stream key: ${streamKey}`);
            return { valid: false };
        }
    } catch (error) {
        console.error(`❌ Error verifying stream key:`, error.message);
        return { valid: false };
    }
}

/**
 * Notify backend that stream has started
 */
async function notifyStreamStart(streamKey) {
    try {
        console.log(`📡 Notifying backend: Stream started - ${streamKey}`);

        await axios.post(
            `${BACKEND_URL}/api/v1/webhooks/stream/start`,
            { streamKey }
        );

        console.log(`✅ Backend notified: Stream started`);
    } catch (error) {
        console.error(`❌ Error notifying stream start:`, error.message);
    }
}

/**
 * Notify backend that stream has ended
 */
async function notifyStreamEnd(streamKey) {
    try {
        console.log(`📡 Notifying backend: Stream ended - ${streamKey}`);

        await axios.post(
            `${BACKEND_URL}/api/v1/webhooks/stream/end`,
            { streamKey }
        );

        console.log(`✅ Backend notified: Stream ended`);
    } catch (error) {
        console.error(`❌ Error notifying stream end:`, error.message);
    }
}

/**
 * Start adaptive bitrate transcoding for a stream
 */
function startAdaptiveTranscoding(streamKey) {
    // Check if already transcoding
    if (activeTranscoders.has(streamKey)) {
        console.log(`⚠️  Transcoder already active for ${streamKey}`);
        return;
    }

    // Input: RTMP stream from Node Media Server
    const inputPath = `rtmp://localhost:1935/live/${streamKey}`;

    // Output: HLS files in media directory
    const outputDir = path.join(__dirname, 'media', 'live', streamKey);

    // Create and start transcoder
    const transcoder = new Transcoder(streamKey, inputPath, outputDir);
    transcoder.start();

    // Store transcoder reference
    activeTranscoders.set(streamKey, transcoder);

    console.log(`🎬 Started adaptive transcoding for ${streamKey}`);
    console.log(`   Input: ${inputPath}`);
    console.log(`   Output: ${outputDir}`);
    console.log(`   HLS Playlist: http://localhost:8000/live/${streamKey}/master.m3u8`);
}

/**
 * Stop adaptive bitrate transcoding for a stream
 */
function stopAdaptiveTranscoding(streamKey) {
    const transcoder = activeTranscoders.get(streamKey);

    if (!transcoder) {
        console.log(`⚠️  No active transcoder for ${streamKey}`);
        return;
    }

    // Stop transcoder
    transcoder.stop();

    // Remove from active transcoders
    activeTranscoders.delete(streamKey);

    console.log(`🛑 Stopped adaptive transcoding for ${streamKey}`);
}

/**
 * Get status of all active transcoders
 */
function getTranscodersStatus() {
    const status = [];

    activeTranscoders.forEach((transcoder, streamKey) => {
        status.push(transcoder.getStatus());
    });

    return status;
}

/**
 * Start VOD recording for a stream
 */
function startRecording(streamKey) {
    // Check if already recording
    if (activeRecorders.has(streamKey)) {
        console.log(`⚠️  Recorder already active for ${streamKey}`);
        return;
    }

    // Input: RTMP stream from Node Media Server
    const inputPath = `rtmp://localhost:1935/live/${streamKey}`;

    // Output: VOD files in media/vods directory
    const outputDir = path.join(__dirname, 'media', 'vods', streamKey);

    // Create and start recorder
    const recorder = new Recorder(streamKey, inputPath, outputDir, BACKEND_URL);
    recorder.start();

    // Store recorder reference
    activeRecorders.set(streamKey, recorder);

    console.log(`🔴 Started VOD recording for ${streamKey}`);
    console.log(`   Input: ${inputPath}`);
    console.log(`   Output: ${outputDir}`);
}

/**
 * Stop VOD recording for a stream
 */
function stopRecording(streamKey) {
    const recorder = activeRecorders.get(streamKey);

    if (!recorder) {
        console.log(`⚠️  No active recorder for ${streamKey}`);
        return;
    }

    // Stop recorder
    recorder.stop();

    // Remove from active recorders
    activeRecorders.delete(streamKey);

    console.log(`🛑 Stopped VOD recording for ${streamKey}`);
}

/**
 * Get status of all active recorders
 */
function getRecordersStatus() {
    const status = [];

    activeRecorders.forEach((recorder, streamKey) => {
        status.push(recorder.getStatus());
    });

    return status;
}

// ═══════════════════════════════════════════════════════════
// EVENT HANDLERS
// ═══════════════════════════════════════════════════════════

/**
 * Pre-publish hook - Called when streamer tries to publish
 */
nms.on('prePublish', async (id, StreamPath, args) => {
    console.log('\n═══════════════════════════════════════════════════');
    console.log('🎥 RTMP PUBLISH ATTEMPT');
    console.log('═══════════════════════════════════════════════════');
    console.log(`Session ID: ${id}`);
    console.log(`Stream Path: ${StreamPath}`);
    console.log(`Arguments:`, args);

    // Extract stream key from path
    // Path format: /live/STREAM_KEY
    const streamKey = StreamPath.split('/').pop();

    if (!streamKey) {
        console.log('❌ No stream key provided');

        // Reject the stream
        const session = nms.getSession(id);
        session.reject();
        return;
    }

    // Verify stream key with backend
    const verification = await verifyStreamKey(streamKey);

    if (!verification.valid) {
        console.log(`❌ Invalid stream key: ${streamKey}`);

        // Reject the stream
        const session = nms.getSession(id);
        session.reject();
        return;
    }

    console.log(`✅ Stream key valid: ${streamKey}`);
    console.log(`   User ID: ${verification.userId}`);
    console.log('═══════════════════════════════════════════════════\n');
});

/**
 * Post-publish hook - Called after stream starts successfully
 */
nms.on('postPublish', async (id, StreamPath, args) => {
    console.log('\n🎬 STREAM STARTED');
    console.log(`Session ID: ${id}`);
    console.log(`Stream Path: ${StreamPath}`);

    // Extract stream key
    const streamKey = StreamPath.split('/').pop();

    // Notify backend
    await notifyStreamStart(streamKey);

    // Start adaptive bitrate transcoding
    // Wait 3 seconds for RTMP stream to stabilize
    setTimeout(() => {
        startAdaptiveTranscoding(streamKey);
        // Start VOD recording alongside transcoding
        startRecording(streamKey);
    }, 3000);

    console.log(`✅ Stream published: ${streamKey}\n`);
});

/**
 * Done-publish hook - Called when stream ends
 */
nms.on('donePublish', async (id, StreamPath, args) => {
    console.log('\n🛑 STREAM ENDED');
    console.log(`Session ID: ${id}`);
    console.log(`Stream Path: ${StreamPath}`);

    // Extract stream key
    const streamKey = StreamPath.split('/').pop();

    // Stop adaptive bitrate transcoding
    stopAdaptiveTranscoding(streamKey);

    // Stop VOD recording
    stopRecording(streamKey);

    // Notify backend
    await notifyStreamEnd(streamKey);

    console.log(`✅ Stream ended: ${streamKey}\n`);
});

/**
 * Pre-play hook - Called when viewer tries to play stream
 */
nms.on('prePlay', (id, StreamPath, args) => {
    console.log('\n👁️  VIEWER CONNECTING');
    console.log(`Session ID: ${id}`);
    console.log(`Stream Path: ${StreamPath}`);
    console.log(`Arguments:`, args);
    console.log('✅ Viewer connected\n');
});

/**
 * Done-play hook - Called when viewer stops watching
 */
nms.on('donePlay', (id, StreamPath, args) => {
    console.log('\n👋 VIEWER DISCONNECTED');
    console.log(`Session ID: ${id}`);
    console.log(`Stream Path: ${StreamPath}`);
    console.log('✅ Viewer disconnected\n');
});

// ═══════════════════════════════════════════════════════════
// START SERVER
// ═══════════════════════════════════════════════════════════

nms.run();

console.log('\n');
console.log('═══════════════════════════════════════════════════');
console.log('🚀 GOLIVE MEDIA SERVER - ADAPTIVE BITRATE STREAMING');
console.log('═══════════════════════════════════════════════════');
console.log(`RTMP Server: rtmp://localhost:${config.rtmp.port}/live`);
console.log(`HLS Server: http://localhost:${config.http.port}/live`);
console.log(`Backend API: ${BACKEND_URL}`);
console.log('═══════════════════════════════════════════════════');
console.log('\n📺 Quality Levels:');
console.log('   • Source: 1080p60 @ 6000 kbps');
console.log('   • High:   720p60  @ 4500 kbps');
console.log('   • Medium: 720p30  @ 3000 kbps');
console.log('   • Low:    480p30  @ 1500 kbps');
console.log('   • Auto:   360p30  @ 800 kbps');
console.log('\n💡 Usage:');
console.log('   RTMP URL: rtmp://localhost:1935/live');
console.log('   Stream Key: [Get from backend /api/v1/streams/my-stream/key]');
console.log('   HLS Playlist: http://localhost:8000/live/{streamKey}/master.m3u8');
console.log('═══════════════════════════════════════════════════\n');

// Graceful shutdown
process.on('SIGINT', () => {
    console.log('\n🛑 Shutting down media server...');

    // Stop all active transcoders
    activeTranscoders.forEach((transcoder, streamKey) => {
        console.log(`   Stopping transcoder: ${streamKey}`);
        transcoder.stop();
    });

    // Stop all active recorders
    activeRecorders.forEach((recorder, streamKey) => {
        console.log(`   Stopping recorder: ${streamKey}`);
        recorder.stop();
    });

    console.log('✅ Media server stopped');
    process.exit(0);
});

// Export for testing
module.exports = {
    nms,
    config,
    getTranscodersStatus,
    getRecordersStatus
};