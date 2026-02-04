import React from 'react';
import { Sparkles, Activity, Mic } from 'lucide-react';
import { motion } from 'framer-motion';

export const Layout = ({ children }: { children: React.ReactNode }) => {
    return (
        <div className="min-h-screen text-white relative selection:bg-h-purple selection:text-white">
            {/* Background Decor */}
            <div className="fixed inset-0 pointer-events-none overflow-hidden">
                <motion.div
                    animate={{
                        scale: [1, 1.2, 1],
                        opacity: [0.3, 0.5, 0.3],
                        rotate: [0, 90, 0]
                    }}
                    transition={{
                        duration: 15,
                        repeat: Infinity,
                        ease: "easeInOut"
                    }}
                    className="absolute -top-[20%] -left-[10%] w-[50%] h-[50%] bg-h-purple/20 blur-[120px] rounded-full"
                />
                <motion.div
                    animate={{
                        scale: [1, 1.3, 1],
                        opacity: [0.2, 0.4, 0.2],
                        x: [0, -50, 0]
                    }}
                    transition={{
                        duration: 20,
                        repeat: Infinity,
                        ease: "easeInOut",
                        delay: 2
                    }}
                    className="absolute top-[40%] -right-[10%] w-[40%] h-[40%] bg-h-blue/10 blur-[100px] rounded-full"
                />
            </div>

            <nav className="relative z-50 glass-panel border-b border-white/5 px-6 py-4 flex items-center justify-between">
                <div className="flex items-center gap-2">
                    <div className="bg-gradient-to-tr from-h-blue to-h-purple p-2 rounded-lg">
                        <Sparkles className="w-5 h-5 text-white" />
                    </div>
                    <span className="font-bold text-xl tracking-tight">Interview<span className="text-h-cyan">Solo</span></span>
                </div>

                <div className="flex gap-6 text-sm font-medium text-gray-400">
                    <span className="hover:text-white cursor-pointer transition-colors">History</span>
                    <span className="hover:text-white cursor-pointer transition-colors">Settings</span>
                    <div className="w-px h-4 bg-white/20 self-center" />
                    <div className="flex items-center gap-2 text-h-purple">
                        <Activity className="w-4 h-4" />
                        <span>v1.0 Beta</span>
                    </div>
                </div>
            </nav>

            <main className="relative z-10 container mx-auto px-4 py-8">
                {children}
            </main>
        </div>
    );
};
