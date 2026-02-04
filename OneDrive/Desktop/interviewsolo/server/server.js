import express from 'express';
import cors from 'cors';
import multer from 'multer';
import dotenv from 'dotenv';
import { fileURLToPath } from 'url';
import { dirname, join } from 'path';
import fs from 'fs';

dotenv.config();

const app = express();
const PORT = process.env.PORT || 5000;

// Middleware
app.use(cors());
app.use(express.json());

// Setup Uploads Directory
const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);
const uploadsDir = join(__dirname, 'uploads');
if (!fs.existsSync(uploadsDir)) {
    fs.mkdirSync(uploadsDir);
}

// Configure Multer
const storage = multer.diskStorage({
    destination: function (req, file, cb) {
        cb(null, uploadsDir)
    },
    filename: function (req, file, cb) {
        cb(null, file.fieldname + '-' + Date.now() + '.webm')
    }
})
const upload = multer({ storage: storage });

// Database Mock (In-memory)
let sessions = [];

// --- Routes ---

app.get('/', (req, res) => {
    res.send({ message: 'Holistic Interview Intelligence API is Running' });
});

// 1. Upload Audio
app.post('/api/upload-audio', upload.single('audio'), (req, res) => {
    if (!req.file) {
        return res.status(400).send('No file uploaded.');
    }
    // In a real app, send this file to Whisper API here
    res.json({
        message: 'File uploaded successfully',
        filename: req.file.filename,
        path: req.file.path
    });
});

// 2. Analyze Speech (Heuristic)
app.post('/api/analyze-speech', (req, res) => {
    const { transcript } = req.body;

    if (!transcript) {
        return res.json({ wpm: 0, fillers: 0, fillerWords: [] });
    }

    const words = transcript.trim().split(/\s+/);
    const wordCount = words.length;
    // Assume average speaking time based on word count for now if duration not sent, 
    // or expected the client calculates WPM. 
    // Let's calculate simple metrics.

    const fillerRegex = /\b(um|uh|like|you know|sort of|kind of)\b/gi;
    const fillersFound = transcript.match(fillerRegex) || [];

    res.json({
        wordCount,
        fillers: fillersFound.length,
        fillerWords: fillersFound,
        estimatedDurationSec: Math.ceil(wordCount / 2.5) // ~150 wpm avg
    });
});

// 3. Generate Feedback (LLM Mock/Real)
app.post('/api/generate-feedback', async (req, res) => {
    const { metrics, transcript } = req.body;

    // Check for API Key (Simulation)
    const hasOpenAI = !!process.env.OPENAI_API_KEY;

    // Mock Response Structure
    const feedback = {
        score: Math.floor(Math.random() * (95 - 75) + 75), // Random 75-95
        strengths: [
            "You maintained good eye contact throughout the answer.",
            "Your speech volume was consistent and clear.",
            "Structuring the answer using 'Situation, Task, Action' worked well."
        ],
        weaknesses: [
            `Detected ${metrics?.fillers || 0} filler words. Try to pause instead.`,
            "You seemed to look away when thinking about complex parts.",
            "Pacing was a bit fast in the beginning."
        ],
        tips: [
            "Practice the STAR method for behavioral questions.",
            "Take a breath before answering to calm nerves.",
            "Use hand gestures more naturally to emphasize points."
        ]
    };

    // If we had a real key, we'd call OpenAI here
    /*
    if (hasOpenAI) {
        // ... call OpenAI ...
    }
    */

    // Simulate Network Delay
    setTimeout(() => {
        res.json(feedback);
    }, 1500);
});

// Start Server
app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});
