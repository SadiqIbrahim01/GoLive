const NodeMediaServer = require('node-media-server');
const ffmpeg = require('fluent-ffmpeg');
const axios = require('axios');

console.log('✅ node-media-server loaded');
console.log('✅ fluent-ffmpeg loaded');
console.log('✅ axios loaded');

// Test FFmpeg path
ffmpeg.getAvailableFormats((err, formats) => {
    if (err) {
        console.log('❌ FFmpeg not accessible:', err.message);
    } else {
        console.log('✅ FFmpeg is accessible and working!');
    }
});