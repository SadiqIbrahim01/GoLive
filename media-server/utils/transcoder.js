/**
 * FFmpeg Transcoder for Adaptive Bitrate Streaming
 * 
 * This module handles spawning FFmpeg processes to transcode
 * a single input stream into multiple quality levels simultaneously.
 */

const { spawn } = require('child_process');
const path = require('path');
const fs = require('fs');
const {
    getAllProfiles,
    getVideoFilter,
    getEncodingOptions,
    getHLSOptions,
    getBandwidth
} = require('../config/qualities');

class Transcoder {
    constructor(streamKey, inputPath, outputDir) {
        this.streamKey = streamKey;
        this.inputPath = inputPath;
        this.outputDir = outputDir;
        this.ffmpegProcess = null;
        this.isRunning = false;
    }

    /**
     * Start transcoding with adaptive bitrate
     * Creates multiple quality outputs from single input
     */
    start() {
        if (this.isRunning) {
            console.log(`⚠️  Transcoder already running for ${this.streamKey}`);
            return;
        }

        console.log(`🎬 Starting adaptive bitrate transcoder for ${this.streamKey}`);

        // Ensure output directory exists
        this.ensureDirectories();

        // Build FFmpeg command
        const ffmpegArgs = this.buildFFmpegCommand();

        // Spawn FFmpeg process
        this.ffmpegProcess = spawn('ffmpeg', ffmpegArgs);

        this.isRunning = true;

        // Handle FFmpeg output
        this.ffmpegProcess.stdout.on('data', (data) => {
            // FFmpeg outputs to stderr, not stdout
        });

        this.ffmpegProcess.stderr.on('data', (data) => {
            const output = data.toString();

            // Log important messages
            if (output.includes('error') || output.includes('Error')) {
                console.error(`❌ FFmpeg error for ${this.streamKey}:`, output);
            }

            // Log frame info every 100 frames for monitoring
            if (output.includes('frame=') && Math.random() < 0.01) {
                const match = output.match(/frame=\s*(\d+)/);
                if (match) {
                    console.log(`📊 ${this.streamKey}: Processed ${match[1]} frames`);
                }
            }
        });

        this.ffmpegProcess.on('close', (code) => {
            this.isRunning = false;

            if (code === 0) {
                console.log(`✅ Transcoder stopped normally for ${this.streamKey}`);
            } else {
                console.log(`⚠️  Transcoder exited with code ${code} for ${this.streamKey}`);
            }
        });

        this.ffmpegProcess.on('error', (err) => {
            console.error(`❌ Failed to start FFmpeg for ${this.streamKey}:`, err);
            this.isRunning = false;
        });

        // Create master playlist
        this.createMasterPlaylist();

        console.log(`✅ Transcoder started for ${this.streamKey}`);
    }

    /**
     * Stop transcoding
     */
    stop() {
        if (!this.isRunning || !this.ffmpegProcess) {
            return;
        }

        console.log(`🛑 Stopping transcoder for ${this.streamKey}`);

        // Send quit command to FFmpeg
        this.ffmpegProcess.stdin.write('q');

        // Force kill after 5 seconds if not stopped
        setTimeout(() => {
            if (this.ffmpegProcess && this.isRunning) {
                this.ffmpegProcess.kill('SIGKILL');
            }
        }, 5000);

        this.isRunning = false;
    }

    /**
     * Build FFmpeg command arguments for multi-quality transcoding
     * @returns {Array} FFmpeg arguments array
     */
    buildFFmpegCommand() {
        const args = [];
        const profiles = getAllProfiles();

        // Input options
        args.push(
            '-i', this.inputPath,
            '-y', // Overwrite output files
            '-err_detect', 'ignore_err', // Ignore minor errors
            '-fflags', '+genpts' // Generate presentation timestamps
        );

        // For each quality profile, add encoding options
        profiles.forEach((profile, index) => {
            // Map video stream
            args.push('-map', '0:v');

            // Map audio stream
            args.push('-map', '0:a');

            // Video filter
            args.push(`-filter:v:${index}`, getVideoFilter(profile));

            // Encoding options for this stream
            const encodingOpts = getEncodingOptions(profile);
            encodingOpts.forEach((opt, i) => {
                // Add stream specifier for video/audio options
                if (opt === '-c:v' || opt.startsWith('-b:v') || opt.startsWith('-maxrate') ||
                    opt.startsWith('-bufsize') || opt.startsWith('-preset') ||
                    opt.startsWith('-profile:v') || opt.startsWith('-level') ||
                    opt.startsWith('-g') || opt.startsWith('-keyint') || opt.startsWith('-sc_threshold') ||
                    opt.startsWith('-pix_fmt')) {
                    args.push(opt.replace(':v', `:v:${index}`));
                } else if (opt === '-c:a' || opt.startsWith('-b:a') ||
                    opt.startsWith('-ar') || opt.startsWith('-ac')) {
                    args.push(opt.replace(':a', `:a:${index}`));
                } else {
                    args.push(opt);
                }
            });
        });

        // HLS output options
        args.push(
            ...getHLSOptions(),

            // Variable stream mapping for master playlist
            '-var_stream_map', this.buildStreamMap(),

            // Master playlist path
            '-master_pl_name', 'master.m3u8',

            // Individual quality playlist pattern
            path.join(this.outputDir, '%v', 'playlist.m3u8')
        );

        return args;
    }

    /**
     * Build var_stream_map for FFmpeg
     * Maps video/audio streams to quality levels
     * @returns {string} Stream map string
     */
    buildStreamMap() {
        const profiles = getAllProfiles();
        return profiles.map((profile, index) => {
            return `v:${index},a:${index},name:${profile.name}`;
        }).join(' ');
    }

    /**
     * Ensure all necessary directories exist
     */
    ensureDirectories() {
        // Create main output directory
        if (!fs.existsSync(this.outputDir)) {
            fs.mkdirSync(this.outputDir, { recursive: true });
        }

        // Create directory for each quality level
        getAllProfiles().forEach(profile => {
            const qualityDir = path.join(this.outputDir, profile.name);
            if (!fs.existsSync(qualityDir)) {
                fs.mkdirSync(qualityDir, { recursive: true });
            }
        });
    }

    /**
     * Create HLS master playlist
     * Lists all available quality levels with bandwidth info
     */
    createMasterPlaylist() {
        const profiles = getAllProfiles();

        let playlist = '#EXTM3U\n';
        playlist += '#EXT-X-VERSION:3\n\n';

        profiles.forEach(profile => {
            const bandwidth = getBandwidth(profile);

            playlist += `#EXT-X-STREAM-INF:BANDWIDTH=${bandwidth},RESOLUTION=${profile.width}x${profile.height},NAME="${profile.name}"\n`;
            playlist += `${profile.name}/playlist.m3u8\n\n`;
        });

        const masterPath = path.join(this.outputDir, 'master.m3u8');
        fs.writeFileSync(masterPath, playlist);

        console.log(`📝 Created master playlist: ${masterPath}`);
    }

    /**
     * Get transcoder status
     * @returns {Object} Status object
     */
    getStatus() {
        return {
            streamKey: this.streamKey,
            isRunning: this.isRunning,
            inputPath: this.inputPath,
            outputDir: this.outputDir,
            qualities: getAllProfiles().map(p => p.name)
        };
    }
}

module.exports = Transcoder;