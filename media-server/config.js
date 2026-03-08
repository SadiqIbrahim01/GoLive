module.exports = {
    // FFmpeg path (verify this matches your installation)
    ffmpegPath: 'C:\\ffmpeg\\bin\\ffmpeg.exe',

    // Spring Boot backend URL
    backendUrl: 'http://localhost:8080',

    // RTMP server configuration
    rtmp: {
        port: 1935,
        chunk_size: 60000,
        gop_cache: true,
        ping: 30,
        ping_timeout: 60
    },

    // HTTP server for HLS
    http: {
        port: 8000,
        allow_origin: '*'
    },

    // Transcoding profiles
    transcoding: {
        enabled: true,
        profiles: {
            // 1080p - High quality
            '1080p': {
                width: 1920,
                height: 1080,
                bitrate: '5000k',
                fps: 30,
                profile: 'main'
            },
            // 720p - Medium quality
            '720p': {
                width: 1280,
                height: 720,
                bitrate: '3000k',
                fps: 30,
                profile: 'main'
            },
            // 480p - Low quality
            '480p': {
                width: 854,
                height: 480,
                bitrate: '1500k',
                fps: 30,
                profile: 'baseline'
            },
            // 360p - Mobile quality
            '360p': {
                width: 640,
                height: 360,
                bitrate: '800k',
                fps: 30,
                profile: 'baseline'
            }
        }
    },

    // HLS configuration
    hls: {
        segmentDuration: 2,  // seconds per segment
        playlistLength: 6,   // number of segments in playlist
        cleanup: true        // delete old segments
    },

    // Storage paths
    paths: {
        media: './media',
        hls: './media/hls',
        recordings: './media/recordings'
    }
};