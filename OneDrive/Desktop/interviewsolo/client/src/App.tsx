import React, { useState } from 'react';
import { Layout } from './components/Layout';
import { InterviewPage } from './pages/InterviewPage';
import { motion, AnimatePresence } from 'framer-motion';

function App() {
  const [started, setStarted] = useState(false);

  return (
    <Layout>
      <AnimatePresence mode="wait">
        {!started ? (
          <motion.div
            key="landing"
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -20 }}
            className="flex flex-col items-center justify-center min-h-[80vh] text-center px-4"
          >
            <h1 className="text-6xl font-extrabold mb-6 bg-clip-text text-transparent bg-gradient-to-r from-h-blue via-h-purple to-h-cyan">
              Holistic Interview Intelligence
            </h1>
            <p className="text-xl text-gray-300 mb-12 max-w-2xl leading-relaxed">
              Master your interview skills with real-time AI feedback on your <span className="text-h-cyan">verbal</span> and <span className="text-h-purple">non-verbal</span> performance.
            </p>

            <button
              onClick={() => setStarted(true)}
              className="glass-btn px-12 py-4 rounded-full text-xl font-bold tracking-wide hover:scale-105 transition-transform"
            >
              Start Practice Session
            </button>

            <motion.div
              initial="hidden"
              animate="visible"
              variants={{
                hidden: { opacity: 0 },
                visible: {
                  opacity: 1,
                  transition: {
                    staggerChildren: 0.2
                  }
                }
              }}
              className="mt-20 grid grid-cols-1 md:grid-cols-3 gap-8 w-full max-w-4xl"
            >
              {[
                { title: "Eye Contact", val: "Vision AI", delay: 0 },
                { title: "Speech Clarity", val: "Audio Analysis", delay: 0.1 },
                { title: "Live Feedback", val: "LLM Powered", delay: 0.2 }
              ].map((item, i) => (
                <motion.div
                  key={i}
                  variants={{
                    hidden: { y: 20, opacity: 0 },
                    visible: { y: 0, opacity: 1 }
                  }}
                  whileHover={{ scale: 1.05, borderColor: "rgba(168, 85, 247, 0.5)" }}
                  className="glass-panel p-6 rounded-2xl border border-white/5 transition-colors cursor-default"
                >
                  <h3 className="text-h-blue font-bold text-lg mb-2">{item.title}</h3>
                  <p className="text-gray-400">{item.val}</p>
                </motion.div>
              ))}
            </motion.div>
          </motion.div>
        ) : (
          <motion.div
            key="interview"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            className="w-full"
          >
            <InterviewPage onBack={() => setStarted(false)} />
          </motion.div>
        )}
      </AnimatePresence>
    </Layout>
  );
}

export default App;
