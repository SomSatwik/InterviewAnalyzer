import React, { useEffect, useRef, useState } from 'react';
import { Mic, MicOff } from 'lucide-react';
import clsx from 'clsx';
import { motion } from 'framer-motion';

export const VoiceRecorder = ({ isActive, onTranscriptUpdate }: { isActive: boolean, onTranscriptUpdate: (t: string) => void }) => {
    const [transcript, setTranscript] = useState('');
    const canvasRef = useRef<HTMLCanvasElement>(null);
    const audioContextRef = useRef<AudioContext | null>(null);
    const analyserRef = useRef<AnalyserNode | null>(null);
    const dataArrayRef = useRef<Uint8Array | null>(null);
    const recognitionRef = useRef<any>(null);

    // Initialize Speech Recognition
    useEffect(() => {
        if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
            const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
            recognitionRef.current = new SpeechRecognition();
            recognitionRef.current.continuous = true;
            recognitionRef.current.interimResults = true;

            recognitionRef.current.onresult = (event: any) => {
                let interimTranscript = '';
                let finalTranscript = '';

                for (let i = event.resultIndex; i < event.results.length; ++i) {
                    if (event.results[i].isFinal) {
                        finalTranscript += event.results[i][0].transcript;
                    } else {
                        interimTranscript += event.results[i][0].transcript;
                    }
                }

                const currentFull = Array.from(event.results)
                    .map((result: any) => result[0].transcript)
                    .join(' ');

                setTranscript(currentFull);
                onTranscriptUpdate?.(currentFull);
            };
        }
    }, [onTranscriptUpdate]);

    // Audio Visualizer Setup
    useEffect(() => {
        let animationFrameId: number;

        const setupAudio = async () => {
            try {
                const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
                audioContextRef.current = new (window.AudioContext || (window as any).webkitAudioContext)();
                analyserRef.current = audioContextRef.current.createAnalyser();
                const source = audioContextRef.current.createMediaStreamSource(stream);
                source.connect(analyserRef.current);
                analyserRef.current.fftSize = 256;
                const bufferLength = analyserRef.current.frequencyBinCount;
                dataArrayRef.current = new Uint8Array(bufferLength) as any;

                draw();
            } catch (err) {
                console.error("Error accessing microphone:", err);
            }
        };

        const draw = () => {
            if (analyserRef.current && dataArrayRef.current && canvasRef.current) {
                analyserRef.current.getByteFrequencyData(dataArrayRef.current as any);

                const canvas = canvasRef.current;
                const ctx = canvas.getContext('2d');
                if (ctx) {
                    const width = canvas.width;
                    const height = canvas.height;
                    ctx.clearRect(0, 0, width, height);

                    const barWidth = (width / dataArrayRef.current.length) * 2.5;
                    let barHeight;
                    let x = 0;

                    for (let i = 0; i < dataArrayRef.current.length; i++) {
                        barHeight = dataArrayRef.current[i] / 2;

                        // Dynamic Gradient
                        const gradient = ctx.createLinearGradient(0, height, 0, height - barHeight);
                        gradient.addColorStop(0, '#a855f7'); // h-purple
                        gradient.addColorStop(1, '#3b82f6'); // h-blue

                        ctx.fillStyle = gradient;
                        ctx.shadowBlur = 10;
                        ctx.shadowColor = "rgba(168, 85, 247, 0.5)";

                        // Rounded bars
                        ctx.beginPath();
                        ctx.roundRect(x, height - barHeight, barWidth, barHeight, 4);
                        ctx.fill();

                        x += barWidth + 2; // Spacing
                    }
                }
            }
            animationFrameId = requestAnimationFrame(draw);
        };

        if (isActive) {
            setupAudio();
            if (recognitionRef.current) recognitionRef.current.start();
        } else {
            if (recognitionRef.current) recognitionRef.current.stop();
            // Close context
            if (audioContextRef.current) {
                audioContextRef.current.close();
                audioContextRef.current = null;
            }
        }

        return () => {
            cancelAnimationFrame(animationFrameId);
            if (audioContextRef.current) audioContextRef.current.close();
        };
    }, [isActive]);

    return (
        <div className="w-full h-full flex flex-col items-center justify-center relative">
            <canvas
                ref={canvasRef}
                className="w-full h-32 absolute bottom-0 left-0 opacity-50 pointer-events-none"
                width={300}
                height={100}
            />

            <div className="relative z-10">
                {isActive && (
                    <motion.div
                        animate={{ scale: [1, 1.5, 1], opacity: [0.5, 0, 0.5] }}
                        transition={{ duration: 2, repeat: Infinity, ease: "easeInOut" }}
                        className="absolute inset-0 bg-red-500 rounded-full blur-md"
                    />
                )}
                <div className={clsx(
                    "relative p-6 rounded-full border-4 transition-all duration-300",
                    isActive ? "border-red-500 bg-gray-900" : "border-gray-700 bg-gray-800"
                )}>
                    {isActive ? <Mic className="w-8 h-8 text-red-500" /> : <MicOff className="w-8 h-8 text-gray-500" />}
                </div>
            </div>

            <div className="w-full px-4 z-10">
                <p className="text-center text-sm text-gray-400 font-mono h-20 overflow-y-auto w-full bg-black/30 p-2 rounded">
                    {transcript || "Detected speech will appear here..."}
                </p>
            </div>
        </div>
    );
};
