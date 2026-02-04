import React, { useEffect, useRef, useState } from 'react';
import Webcam from 'react-webcam';
import { FaceLandmarker, FilesetResolver, DrawingUtils } from '@mediapipe/tasks-vision';
import clsx from 'clsx';
import { Video, Loader2, ScanFace } from 'lucide-react';
import { motion } from 'framer-motion';

export const WebcamAnalyzer = ({ isActive, onMetricsUpdate }: { isActive: boolean, onMetricsUpdate: (m: any) => void }) => {
    const webcamRef = useRef<Webcam>(null);
    const canvasRef = useRef<HTMLCanvasElement>(null);
    const [faceLandmarker, setFaceLandmarker] = useState<FaceLandmarker | null>(null);
    const [metrics, setMetrics] = useState({ smile: 0, headTilt: 0, attention: 100 });
    const [loading, setLoading] = useState(true);

    // Load MediaPipe
    useEffect(() => {
        const loadModel = async () => {
            const filesetResolver = await FilesetResolver.forVisionTasks(
                "https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.3/wasm"
            );
            const witness = await FaceLandmarker.createFromOptions(filesetResolver, {
                baseOptions: {
                    modelAssetPath: `https://storage.googleapis.com/mediapipe-models/face_landmarker/face_landmarker/float16/1/face_landmarker.task`,
                    delegate: "GPU"
                },
                outputFaceBlendshapes: true,
                runningMode: "VIDEO",
                numFaces: 1
            });
            setFaceLandmarker(witness);
            setLoading(false);
        };
        loadModel();
    }, []);

    // Analysis Loop
    useEffect(() => {
        let animationFrameId: number;

        const analyze = () => {
            if (webcamRef.current && webcamRef.current.video && faceLandmarker && canvasRef.current) {
                const video = webcamRef.current.video;
                if (video.currentTime > 0 && !video.paused && !video.ended) {

                    // Adjust canvas size
                    const videoWidth = video.videoWidth;
                    const videoHeight = video.videoHeight;
                    canvasRef.current.width = videoWidth;
                    canvasRef.current.height = videoHeight;

                    // Detect
                    const results = faceLandmarker.detectForVideo(video, performance.now());
                    const canvasCtx = canvasRef.current.getContext('2d');

                    if (canvasCtx) {
                        canvasCtx.clearRect(0, 0, videoWidth, videoHeight);
                        const drawingUtils = new DrawingUtils(canvasCtx);

                        if (results.faceLandmarks) {
                            for (const landmarks of results.faceLandmarks) {
                                // Minimal drawing
                                drawingUtils.drawConnectors(landmarks, FaceLandmarker.FACE_LANDMARKS_TESSELATION, { color: "#C0C0C070", lineWidth: 1 });
                                drawingUtils.drawConnectors(landmarks, FaceLandmarker.FACE_LANDMARKS_RIGHT_EYE, { color: "#3b82f6" });
                                drawingUtils.drawConnectors(landmarks, FaceLandmarker.FACE_LANDMARKS_LEFT_EYE, { color: "#3b82f6" });
                                drawingUtils.drawConnectors(landmarks, FaceLandmarker.FACE_LANDMARKS_FACE_OVAL, { color: "#E0E0E0" });
                            }
                        }

                        // Extract Metrics from Blendshapes
                        if (results.faceBlendshapes && results.faceBlendshapes.length > 0) {
                            const shapes = results.faceBlendshapes[0].categories;
                            const smileLeft = shapes.find(s => s.categoryName === 'mouthSmileLeft')?.score || 0;
                            const smileRight = shapes.find(s => s.categoryName === 'mouthSmileRight')?.score || 0;
                            const smile = (smileLeft + smileRight) / 2;

                            // Simple Head Tilt Estimate (could use matrix for better rotation)
                            // Just simulation for MVP UI
                            const newMetrics = {
                                ...metrics,
                                smile: Math.round(smile * 100)
                            };
                            setMetrics(newMetrics);
                            onMetricsUpdate(newMetrics);
                        }
                    }
                }
            }
            if (isActive) {
                animationFrameId = requestAnimationFrame(analyze);
            }
        };

        if (isActive && !loading) {
            analyze();
        } else {
            // Clear canvas if stopped
            const ctx = canvasRef.current?.getContext('2d');
            ctx?.clearRect(0, 0, canvasRef.current?.width || 0, canvasRef.current?.height || 0);
        }

        return () => cancelAnimationFrame(animationFrameId);
    }, [isActive, faceLandmarker, loading]);

    return (
        <div className="w-full h-full relative bg-gray-900 flex items-center justify-center overflow-hidden group">
            {loading && (
                <div className="absolute inset-0 z-30 flex flex-col items-center justify-center bg-gray-900/90 text-h-blue backdrop-blur-sm">
                    <Loader2 className="w-10 h-10 animate-spin mb-4" />
                    <p className="animate-pulse">Initializing Vision Systems...</p>
                </div>
            )}

            <Webcam
                ref={webcamRef}
                mirrored
                className="absolute inset-0 w-full h-full object-cover"
                videoConstraints={{ width: 1280, height: 720, facingMode: "user" }}
            />
            <canvas
                ref={canvasRef}
                className="absolute inset-0 w-full h-full object-cover z-10 opacity-70"
            />

            {/* Sci-Fi HUD Overlay */}
            <div className="absolute inset-0 pointer-events-none z-20">
                {/* Corner Brackets */}
                <div className="absolute top-4 left-4 w-16 h-16 border-t-2 border-l-2 border-h-cyan/50 rounded-tl-lg" />
                <div className="absolute top-4 right-4 w-16 h-16 border-t-2 border-r-2 border-h-cyan/50 rounded-tr-lg" />
                <div className="absolute bottom-4 left-4 w-16 h-16 border-b-2 border-l-2 border-h-cyan/50 rounded-bl-lg" />
                <div className="absolute bottom-4 right-4 w-16 h-16 border-b-2 border-r-2 border-h-cyan/50 rounded-br-lg" />

                {/* Scanning Line */}
                {isActive && !loading && (
                    <motion.div
                        initial={{ top: "0%" }}
                        animate={{ top: "100%" }}
                        transition={{
                            duration: 2,
                            repeat: Infinity,
                            ease: "linear",
                            repeatType: "reverse"
                        }}
                        className="absolute left-0 right-0 h-0.5 bg-gradient-to-r from-transparent via-h-cyan to-transparent opacity-50 blur-[1px]"
                    />
                )}
            </div>

            {/* Real-time feedback overlay */}
            {isActive && !loading && (
                <motion.div
                    initial={{ opacity: 0, x: 20 }}
                    animate={{ opacity: 1, x: 0 }}
                    className="absolute top-20 right-4 z-20 flex flex-col gap-3"
                >
                    <div className="glass-panel px-4 py-2 rounded-lg border-l-4 border-l-h-cyan bg-black/60 backdrop-blur-md">
                        <span className="text-[10px] uppercase text-gray-400 tracking-wider">Expression</span>
                        <div className="flex items-center gap-2">
                            <ScanFace className="w-4 h-4 text-h-cyan" />
                            <span className="font-mono text-lg font-bold text-white">
                                {metrics.smile > 50 ? "Smiling" : "Neutral"}
                            </span>
                            <span className={clsx("text-xs font-mono", metrics.smile > 50 ? "text-green-400" : "text-gray-500")}>
                                {metrics.smile}%
                            </span>
                        </div>
                    </div>

                    <div className="glass-panel px-4 py-2 rounded-lg border-l-4 border-l-h-purple bg-black/60 backdrop-blur-md">
                        <span className="text-[10px] uppercase text-gray-400 tracking-wider">Attention</span>
                        <div className="font-mono text-lg font-bold text-white">
                            {metrics.attention > 80 ? "Focused" : "Distracted"}
                        </div>
                    </div>
                </motion.div>
            )}

            {!isActive && !loading && (
                <div className="z-20 text-center">
                    <div className="relative inline-block">
                        <div className="absolute inset-0 bg-h-blue blur-xl opacity-20 animate-pulse" />
                        <Video className="w-16 h-16 text-white/50 relative z-10 mb-4" />
                    </div>
                    <p className="text-gray-300 font-medium tracking-wide">Waiting for session start...</p>
                </div>
            )}
        </div>
    );
};
