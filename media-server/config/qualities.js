/**
 * Quality Profiles for Adaptive Bitrate Streaming
 * 
 * Each profile defines:
 * - Resolution (width x height)
 * - Frame rate (fps)
 * - Video bitrate
 * - Audio bitrate
 * - H.264 encoding preset
 * 
 * These profiles are used by FFmpeg to create multiple quality
 * renditions from a single input stream.
 */

const QUALITY_PROFILES = {
    // Source quality - 1080p60 (highest)
    source: {
        name: 'source',
        width: 1920,
        height: 1080,
        fps: 60,
        videoBitrate: '6000k',
        audioBitrate: '192k',
        preset: 'veryfast',
        profile: 'main',
        level: '4.1',
        keyframeInterval: 60, // 1 keyframe per second at 60fps
        bufferSize: '12000k'
    },

    // High quality - 720p60
    high: {
        name: 'high',
        width: 1280,
        height: 720,
        fps: 60,
        videoBitrate: '4500k',
        audioBitrate: '160k',
        preset: 'veryfast',
        profile: 'main',
        level: '4.0',
        keyframeInterval: 60,
        bufferSize: '9000k'
    },

    // Medium quality - 720p30
    medium: {
        name: 'medium',
        width: 1280,
        height: 720,
        fps: 30,
        videoBitrate: '3000k',
        audioBitrate: '128k',
        preset: 'veryfast',
        profile: 'main',
        level: '3.1',
        keyframeInterval: 30,
        bufferSize: '6000k'
    },

    // Low quality - 480p30
    low: {
        name: 'low',
        width: 854,
        height: 480,
        fps: 30,
        videoBitrate: '1500k',
        audioBitrate: '96k',
        preset: 'veryfast',
        profile: 'main',
        level: '3.0',
        keyframeInterval: 30,
        bufferSize: '3000k'
    },

    // Auto quality - 360p30 (lowest)
    auto: {
        name: 'auto',
        width: 640,
        height: 360,
        fps: 30,
        videoBitrate: '800k',
        audioBitrate: '64k',
        preset: 'veryfast',
        profile: 'baseline',
        level: '3.0',
        keyframeInterval: 30,
        bufferSize: '1600k'
    }
};

/**
 * Get FFmpeg video filter for a specific quality
 * @param {Object} profile - Quality profile
 * @returns {string} FFmpeg video filter string
 */
function getVideoFilter(profile) {
    return `scale=${profile.width}:${profile.height}:flags=lanczos,fps=${profile.fps}`;
}

/**
 * Get FFmpeg encoding options for a specific quality
 * @param {Object} profile - Quality profile
 * @returns {Array} FFmpeg encoding options array
 */
function getEncodingOptions(profile) {
    return [
        // Video codec
        '-c:v', 'libx264',

        // Video bitrate
        '-b:v', profile.videoBitrate,
        '-maxrate', profile.videoBitrate,
        '-bufsize', profile.bufferSize,

        // H.264 encoding settings
        '-preset', profile.preset,
        '-profile:v', profile.profile,
        '-level', profile.level,

        // Keyframe interval (important for HLS)
        '-g', profile.keyframeInterval.toString(),
        '-keyint_min', profile.keyframeInterval.toString(),
        '-sc_threshold', '0', // Disable scene change detection

        // Audio codec
        '-c:a', 'aac',
        '-b:a', profile.audioBitrate,
        '-ar', '48000', // Audio sample rate
        '-ac', '2', // Stereo

        // Pixel format
        '-pix_fmt', 'yuv420p'
    ];
}

/**
 * Get HLS segment options
 * @returns {Array} FFmpeg HLS options array
 */
function getHLSOptions() {
    return [
        // HLS format
        '-f', 'hls',

        // Segment duration (2 seconds)
        '-hls_time', '2',

        // Number of segments to keep (30 segments = 60 seconds of video)
        '-hls_list_size', '30',

        // Delete old segments
        '-hls_flags', 'delete_segments+append_list',

        // Segment filename pattern
        '-hls_segment_filename', '%v/segment_%03d.ts'
    ];
}

/**
 * Get all quality profiles as array
 * @returns {Array} Array of quality profiles
 */
function getAllProfiles() {
    return Object.values(QUALITY_PROFILES);
}

/**
 * Get profile by name
 * @param {string} name - Profile name
 * @returns {Object|null} Quality profile or null if not found
 */
function getProfile(name) {
    return QUALITY_PROFILES[name] || null;
}

/**
 * Get bandwidth estimate for a profile (in bits per second)
 * Used in HLS master playlist
 * @param {Object} profile - Quality profile
 * @returns {number} Bandwidth in bps
 */
function getBandwidth(profile) {
    // Parse bitrate string (e.g., "6000k" -> 6000000)
    const videoBps = parseInt(profile.videoBitrate) * 1000;
    const audioBps = parseInt(profile.audioBitrate) * 1000;
    return videoBps + audioBps;
}

module.exports = {
    QUALITY_PROFILES,
    getAllProfiles,
    getProfile,
    getVideoFilter,
    getEncodingOptions,
    getHLSOptions,
    getBandwidth
};