/** @type {import('tailwindcss').Config} */
export default {
    content: [
        "./index.html",
        "./src/**/*.{js,ts,jsx,tsx}",
    ],
    theme: {
        extend: {
            colors: {
                'h-dark': '#0f172a',    // Slate 900
                'h-purple': '#a855f7',  // Purple 500
                'h-blue': '#3b82f6',    // Blue 500
                'h-cyan': '#06b6d4',    // Cyan 500
                'h-glass': 'rgba(255, 255, 255, 0.1)',
            },
            fontFamily: {
                sans: ['Inter', 'sans-serif'],
            },
            animation: {
                'pulse-slow': 'pulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite',
            }
        },
    },
    plugins: [],
}
