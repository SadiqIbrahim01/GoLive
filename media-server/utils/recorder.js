/**
 * Stream Recorder for VOD (Video on Demand)
 * 
 * Records source quality stream to disk and generates thumbnails
 * Notifies backend when recording is complete
 */

const { spawn } = require('child_process');
const path = require('path');
const fs = require('fs');
const axios = require('axios');

class Recorder {
    constructor(streamKey, inputPath, outputDir, backendUrl) {
        this.streamKey = streamKey;
        this.inputPath = inputPath;
        this.outputDir = outputDir;
        this.backendUrl = backendUrl;
        this.ffmpegProcess = null;
        this.isRunning = false;
        this.recordingPath = null;
        this.startTime = null;
    }

    /**
     * Start recording source quality stream
     */
    start() {
        if (this.isRunning) {
            console.log(`⚠️  Recorder already running for ${this.streamKey}`);
            return;
        }

        console.log(`🔴 Starting VOD recorder for ${this.streamKey}`);
        this.startTime = new Date();

        // Ensure output directory exists
        this.ensureDirectory();

        // Recording path
        this.recordingPath = path.join(this.outputDir, 'recording.mp4');

        // Build FFmpeg recording command
        const ffmpegArgs = this.buildRecordingCommand();

        // Spawn FFmpeg process
        this.ffmpegProcess = spawn('ffmpeg', ffmpegArgs);
        this.isRunning = true;

        // Handle FFmpeg output
        this.ffmpegProcess.stderr.on('data', (data) => {
            const output = data.toString();

            if (output.includes('error') || output.includes('Error')) {
                console.error(`❌ Recording error for ${this.streamKey}:`, output);
            }

            // Log progress every 30 seconds
            if (output.includes('time=') && Math.random() < 0.02) {
                const match = output.match(/time=(\d{2}):(\d{2}):(\d{2})/);
                if (match) {
                    console.log(`🔴 ${this.streamKey}: Recording ${match[0]}`);
                }
            }
        });

        this.ffmpegProcess.on('close', (code) => {
            this.isRunning = false;

            if (code === 0 || code === 255) { // 255 is normal for 'q' quit
                console.log(`✅ Recording completed for ${this.streamKey}`);
                this.postProcess();
            } else {
                console.log(`⚠️  Recording ended with code ${code} for ${this.streamKey}`);
            }
        });

        this.ffmpegProcess.on('error', (err) => {
            console.error(`❌ Failed to start recording for ${this.streamKey}:`, err);
            this.isRunning = false;
        });

        console.log(`✅ Recorder started for ${this.streamKey}`);
        console.log(`   Output: ${this.recordingPath}`);
    }

    /**
     * Stop recording
     */
    stop() {
        if (!this.isRunning || !this.ffmpegProcess) {
            return;
        }

        console.log(`🛑 Stopping recorder for ${this.streamKey}`);

        // Send quit command to FFmpeg (graceful stop)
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
     * Build FFmpeg command for recording source quality
     */
    buildRecordingCommand() {
        return [
            '-i', this.inputPath,
            '-y', // Overwrite output
            
            // Copy video codec (no re-encoding for source quality)
            '-c:v', 'copy',
            
            // Copy audio codec
            '-c:a', 'copy',
            
            // MP4 format with faststart (web-optimized)
            '-f', 'mp4',
            '-movflags', '+faststart',
            
            // Output path
            this.recordingPath
        ];
    }

    /**
     * Post-processing after recording completes
     * 1. Generate thumbnails
     * 2. Get file stats
     * 3. Notify backend
     */
    async postProcess() {
        try {
            console.log(`📝 Post-processing VOD for ${this.streamKey}`);

            // Check if recording file exists and has content
            if (!fs.existsSync(this.recordingPath)) {
                console.error(`❌ Recording file not found: ${this.recordingPath}`);
                return;
            }

            const stats = fs.statSync(this.recordingPath);
            if (stats.size === 0) {
                console.error(`❌ Recording file is empty: ${this.recordingPath}`);
                return;
            }

            console.log(`📊 Recording size: ${(stats.size / 1024 / 1024).toFixed(2)} MB`);

            // Get video duration
            const duration = await this.getVideoDuration();
            console.log(`⏱️  Duration: ${duration} seconds`);

            // Generate 3 thumbnails (10%, 50%, 90% of video)
            const thumbnails = await this.generateThumbnails(duration);
            console.log(`🖼️  Generated ${thumbnails.length} thumbnails`);

            // Notify backend with VOD metadata
            await this.notifyBackend(duration, stats.size, thumbnails);

            console.log(`✅ Post-processing completed for ${this.streamKey}`);
        } catch (error) {
            console.error(`❌ Post-processing failed for ${this.streamKey}:`, error.message);
        }
    }

    /**
     * Get video duration using FFprobe
     */
    getVideoDuration() {
        return new Promise((resolve, reject) => {
            const ffprobe = spawn('ffprobe', [
                '-v', 'error',
                '-show_entries', 'format=duration',
                '-of', 'default=noprint_wrappers=1:nokey=1',
                this.recordingPath
            ]);

            let output = '';

            ffprobe.stdout.on('data', (data) => {
                output += data.toString();
            });

            ffprobe.on('close', (code) => {
                if (code === 0) {
                    const duration = Math.floor(parseFloat(output));
                    resolve(duration);
                } else {
                    reject(new Error('Failed to get video duration'));
                }
            });
        });
    }

    /**
     * Generate 3 thumbnails at different timestamps
     * Returns array of relative thumbnail paths
     */
    async generateThumbnails(duration) {
        if (duration < 3) {
            console.log(`⚠️  Video too short for thumbnails (${duration}s)`);
            return [];
        }

        const timestamps = [
            Math.floor(duration * 0.1),  // 10%
            Math.floor(duration * 0.5),  // 50%
            Math.floor(duration * 0.9)   // 90%
        ];

        const thumbnailPaths = [];

        for (let i = 0; i < timestamps.length; i++) {
            const timestamp = timestamps[i];
            const thumbnailName = `thumbnail_${i + 1}.jpg`;
            const thumbnailPath = path.join(this.outputDir, thumbnailName);

            try {
                await this.extractThumbnail(timestamp, thumbnailPath);
                thumbnailPaths.push(thumbnailName); // Store relative path
                console.log(`  ✓ Generated thumbnail ${i + 1} at ${timestamp}s`);
            } catch (error) {
                console.error(`  ✗ Failed to generate thumbnail ${i + 1}:`, error.message);
            }
        }

        return thumbnailPaths;
    }

    /**
     * Extract a single thumbnail at specified timestamp
     */
    extractThumbnail(timestamp, outputPath) {
        return new Promise((resolve, reject) => {
            const ffmpeg = spawn('ffmpeg', [
                '-ss', timestamp.toString(),
                '-i', this.recordingPath,
                '-vframes', '1',
                '-q:v', '2', // High quality JPEG
                '-vf', 'scale=1280:720', // 720p thumbnail
                '-y',
                outputPath
            ]);

            ffmpeg.on('close', (code) => {
                if (code === 0) {
                    resolve();
                } else {
                    reject(new Error(`FFmpeg exited with code ${code}`));
                }
            });

            ffmpeg.on('error', (err) => {
                reject(err);
            });
        });
    }

    /**
     * Notify backend that recording is complete with metadata
     */
    async notifyBackend(duration, fileSize, thumbnails) {
        try {
            console.log(`📡 Notifying backend about VOD completion`);

            // Build thumbnail URLs (served by media server HTTP)
            const thumbnailUrls = thumbnails.map(thumb => 
                `http://localhost:8000/vods/${this.streamKey}/${thumb}`
            );

            const vodUrl = `http://localhost:8000/vods/${this.streamKey}/recording.mp4`;
            const recordingPath = this.recordingPath;

            const response = await axios.post(
                `${this.backendUrl}/api/v1/webhooks/stream/recording-complete`,
                {
                    streamKey: this.streamKey,
                    vodUrl,
                    thumbnailUrls: JSON.stringify(thumbnailUrls),
                    durationSeconds: duration,
                    fileSizeBytes: fileSize,
                    recordingPath
                }
            );

            console.log(`✅ Backend notified: VOD complete`);
        } catch (error) {
            console.error(`❌ Failed to notify backend:`, error.message);
        }
    }

    /**
     * Ensure output directory exists
     */
    ensureDirectory() {
        if (!fs.existsSync(this.outputDir)) {
            fs.mkdirSync(this.outputDir, { recursive: true });
        }
    }

    /**
     * Get recorder status
     */
    getStatus() {
        return {
            streamKey: this.streamKey,
            isRunning: this.isRunning,
            recordingPath: this.recordingPath,
            startTime: this.startTime
        };
    }
}

module.exports = Recorder;