import React from 'react';
import { ResponsiveContainer, RadarChart, PolarGrid, PolarAngleAxis, PolarRadiusAxis, Radar, Tooltip } from 'recharts';
import { Download, RefreshCw, Trophy, AlertTriangle } from 'lucide-react';

interface DashboardProps {
    data: any;
    onRetry: () => void;
}

export const Dashboard = ({ data, onRetry }: DashboardProps) => {
    const { speech, vision, feedback } = data;

    const radarData = [
        { subject: 'Eye Contact', A: vision.eyeContactScore || 85, fullMark: 100 },
        { subject: 'Confidence', A: feedback.score || 78, fullMark: 100 },
        { subject: 'Clarity', A: 90 - (speech.fillers * 2), fullMark: 100 }, // Penalize fillers for clarity mock
        { subject: 'Smile', A: vision.smileScore || 50, fullMark: 100 },
        { subject: 'Pacing', A: speech.estimatedDurationSec > 30 ? 90 : 60, fullMark: 100 }, // Mock heuristic
        { subject: 'Posture', A: vision.postureScore || 92, fullMark: 100 },
    ];

    return (
        <div className="bg-black/40 glass-panel rounded-2xl p-8 h-full overflow-y-auto animate-fadeIn w-full">
            <div className="flex justify-between items-center mb-8">
                <div>
                    <h2 className="text-3xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-h-blue to-h-purple">
                        Performance Report
                    </h2>
                    <p className="text-gray-400">Score: <span className="text-white font-bold">{feedback.score}/100</span></p>
                </div>
                <div className="flex gap-4">
                    <button onClick={onRetry} className="glass-btn px-6 py-2 rounded-lg flex items-center gap-2 text-sm font-bold">
                        <RefreshCw className="w-4 h-4" /> New Session
                    </button>
                    <button className="bg-white/5 hover:bg-white/10 px-4 py-2 rounded-lg flex items-center gap-2 text-sm border border-white/10">
                        <Download className="w-4 h-4" /> PDF
                    </button>
                </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
                {/* Radar Chart */}
                <div className="bg-white/5 rounded-2xl p-4 flex flex-col items-center justify-center border border-white/5">
                    <h3 className="text-h-cyan font-bold mb-4">Competency Radar</h3>
                    <div className="w-full h-[250px]">
                        <ResponsiveContainer width="100%" height="100%">
                            <RadarChart cx="50%" cy="50%" outerRadius="80%" data={radarData}>
                                <PolarGrid stroke="#ffffff20" />
                                <PolarAngleAxis dataKey="subject" tick={{ fill: '#94a3b8', fontSize: 12 }} />
                                <PolarRadiusAxis angle={30} domain={[0, 100]} tick={false} axisLine={false} />
                                <Radar
                                    name="You"
                                    dataKey="A"
                                    stroke="#a855f7"
                                    strokeWidth={3}
                                    fill="#a855f7"
                                    fillOpacity={0.3}
                                />
                                <Tooltip
                                    contentStyle={{ backgroundColor: '#0f172a', borderColor: '#334155' }}
                                    itemStyle={{ color: '#fff' }}
                                />
                            </RadarChart>
                        </ResponsiveContainer>
                    </div>
                </div>

                {/* AI Feedback */}
                <div className="md:col-span-2 space-y-4">
                    <div className="bg-gradient-to-r from-h-blue/10 to-h-purple/10 border border-h-blue/20 rounded-xl p-6">
                        <div className="flex items-center gap-3 mb-3">
                            <Trophy className="text-yellow-400 w-6 h-6" />
                            <h3 className="font-bold text-xl">Top Strengths</h3>
                        </div>
                        <ul className="list-disc list-inside text-gray-300 space-y-2">
                            {feedback.strengths.map((s: string, i: number) => (
                                <li key={i}>{s}</li>
                            ))}
                        </ul>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div className="bg-red-500/5 border border-red-500/20 rounded-xl p-5">
                            <div className="flex items-center gap-2 mb-2">
                                <AlertTriangle className="text-red-400 w-5 h-5" />
                                <h4 className="text-red-400 font-bold">Improvement Areas</h4>
                            </div>
                            <ul className="list-disc list-inside text-gray-400 text-sm space-y-1">
                                {feedback.weaknesses.map((w: string, i: number) => (
                                    <li key={i}>{w}</li>
                                ))}
                            </ul>
                        </div>
                        <div className="bg-blue-500/5 border border-blue-500/20 rounded-xl p-5">
                            <h4 className="text-blue-400 font-bold mb-2">Actionable Tips</h4>
                            <ul className="list-disc list-inside text-gray-400 text-sm space-y-1">
                                {feedback.tips.map((t: string, i: number) => (
                                    <li key={i}>{t}</li>
                                ))}
                            </ul>
                        </div>
                    </div>
                </div>
            </div>

            {/* Transcript Debug (Bottom) */}
            <div className="mt-8 p-4 bg-white/5 rounded-xl border border-white/5">
                <h4 className="text-xs uppercase text-gray-500 font-bold mb-2">Transcript Analysis</h4>
                <p className="font-mono text-sm text-gray-400">{speech.wordCount} words | {speech.fillers} fillers detected.</p>
            </div>

        </div>
    );
};
