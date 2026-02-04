import React, { useState, useEffect } from 'react';
import { WebcamAnalyzer } from '../components/WebcamAnalyzer';
import { VoiceRecorder } from '../components/VoiceRecorder';
import { Dashboard } from '../components/Dashboard';
import { motion } from 'framer-motion';
import { Play, Square, ArrowRight, Loader2 } from 'lucide-react';
import { analyzeSpeech, generateFeedback } from '../services/api';

export const InterviewPage = ({ onBack }: { onBack: () => void }) => {
    const [phase, setPhase] = useState<'prep' | 'interview' | 'processing' | 'results'>('prep');
    const [timeLeft, setTimeLeft] = useState(60);
    const [isActive, setIsActive] = useState(false);

    // State for accumulation
    const [transcript, setTranscript] = useState('');
    const [liveMetrics, setLiveMetrics] = useState({ smile: 0, headTilt: 0, attention: 100 });

    // Final Results
    const [analysisResults, setAnalysisResults] = useState<any>(null);

    // Mock Question Rotation
    const questions = [
        "Tell me about a time you failed and how you handled it.",
        "What are your greatest strengths and weaknesses?",
        "Where do you see yourself in 5 years?",
        "Describe a challenging project you worked on."
    ];
    const [currentQuestion, setCurrentQuestion] = useState(questions[0]);

    useEffect(() => {
        let interval: any;
        if (isActive && timeLeft > 0) {
            interval = setInterval(() => setTimeLeft((t) => t - 1), 1000);
        } else if (timeLeft === 0 && isActive) {
            stopInterview();
        }
        return () => clearInterval(interval);
    }, [isActive, timeLeft]);

    const startInterview = () => {
        setPhase('interview');
        setTranscript('');
        setIsActive(true);
        setCurrentQuestion(questions[Math.floor(Math.random() * questions.length)]);
    };

    const stopInterview = async () => {
        setIsActive(false);
        setPhase('processing');

        try {
            // 1. Analyze Speech (Heuristic)
            const speechData = await analyzeSpeech(transcript);

            // 2. Aggregate Vision Data (Mock average for now, ideally we track array of metrics)
            const visionData = {
                eyeContactScore: liveMetrics.attention, // Use last known or average
                postureScore: 100 - liveMetrics.headTilt,
                smileScore: liveMetrics.smile
            };

            const combinedMetrics = { ...speechData, ...visionData };

            // 3. Generate Feedback (LLM)
            const feedback = await generateFeedback(combinedMetrics, transcript);

            setAnalysisResults({
                speech: speechData,
                vision: visionData,
                feedback: feedback
            });

            setPhase('results');
        } catch (error) {
            console.error("Analysis failed", error);
            setPhase('prep'); // Fallback
        }
    };

    return (
        <div className="max-w-6xl mx-auto grid grid-cols-1 lg:grid-cols-3 gap-6 h-[85vh]">
            {/* Left Column: Visual Feedback or Dashboard */}
            <div className="lg:col-span-2 flex flex-col gap-4 h-full">
                {phase === 'results' && analysisResults ? (
                    <Dashboard data={analysisResults} onRetry={() => { setPhase('prep'); setTimeLeft(60); }} />
                ) : phase === 'processing' ? (
                    <div className="flex-1 glass-panel rounded-2xl flex flex-col items-center justify-center animate-pulse">
                        <Loader2 className="w-16 h-16 text-h-purple animate-spin mb-6" />
                        <h2 className="text-2xl font-bold">Analyzing Performance...</h2>
                        <p className="text-gray-400">Generating AI feedback on your content and delivery.</p>
                    </div>
                ) : (
                    <div className="relative flex-1 bg-black/50 rounded-2xl overflow-hidden glass-panel border border-white/10 shadow-2xl">
                        {/* Webcam Component */}
                        <WebcamAnalyzer isActive={isActive} onMetricsUpdate={setLiveMetrics} />

                        {/* Overlay UI */}
                        <div className="absolute top-4 left-4 right-4 flex justify-between items-start z-20">
                            <div className="bg-black/60 backdrop-blur-md px-4 py-2 rounded-lg border border-white/10 text-white/90">
                                <span className="text-xs uppercase tracking-wider text-gray-400 block">Question</span>
                                <p className="text-lg font-medium max-w-lg leading-snug">{currentQuestion}</p>
                            </div>
                            <div className={`px-4 py-2 rounded-lg font-mono text-2xl font-bold border ${timeLeft < 10 ? 'bg-red-500/20 border-red-500 text-red-400' : 'bg-black/60 border-white/10'}`}>
                                00:{timeLeft.toString().padStart(2, '0')}
                            </div>
                        </div>

                        {/* Controls */}
                        <div className="absolute bottom-8 left-1/2 -translate-x-1/2 flex gap-4 z-20">
                            {phase === 'prep' && (
                                <button onClick={startInterview} className="glass-btn px-8 py-3 rounded-full flex items-center gap-2 font-bold text-lg group">
                                    <Play className="fill-white" /> Start Answer
                                </button>
                            )}
                            {phase === 'interview' && (
                                <button onClick={stopInterview} className="bg-red-500 hover:bg-red-600 text-white px-8 py-3 rounded-full flex items-center gap-2 font-bold text-lg transition-colors shadow-lg shadow-red-900/50">
                                    <Square className="fill-white" /> Finish
                                </button>
                            )}
                        </div>
                    </div>
                )}
            </div>

            {/* Right Column: Audio & Metrics (Hidden on Results to maximize Dashboard space, or kept for reference?) */}
            {/* Logic: If on results, maybe show something else or keep it. Let's hide if results to give full width. */}
            {phase !== 'results' && phase !== 'processing' && (
                <div className="glass-panel rounded-2xl p-4 flex flex-col gap-4 border border-white/10">
                    <h3 className="text-gray-400 uppercase text-xs font-bold tracking-widest mb-2">Real-time Analytics</h3>

                    <div className="flex-1 bg-black/20 rounded-xl p-4 overflow-hidden relative">
                        <VoiceRecorder isActive={isActive} onTranscriptUpdate={setTranscript} />
                    </div>

                    {/* Live Metrics */}
                    <div className="grid grid-cols-2 gap-3">
                        <div className="bg-white/5 p-3 rounded-lg">
                            <div className="text-xs text-gray-500">Live Smile</div>
                            <div className="text-xl font-mono text-h-cyan">{liveMetrics.smile}%</div>
                        </div>
                        <div className="bg-white/5 p-3 rounded-lg">
                            <div className="text-xs text-gray-500">Head Pose</div>
                            <div className="text-xl font-mono text-h-purple">{liveMetrics.attention < 80 ? 'Distracted' : 'Focused'}</div>
                        </div>
                    </div>

                    <button onClick={onBack} className="mt-auto text-sm text-gray-500 hover:text-white transition-colors flex items-center gap-2">
                        <ArrowRight className="rotate-180 w-4 h-4" /> Back to Home
                    </button>
                </div>
            )}
        </div>
    );
};
