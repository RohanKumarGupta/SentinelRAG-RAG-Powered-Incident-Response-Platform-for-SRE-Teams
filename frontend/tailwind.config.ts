import type { Config } from 'tailwindcss';

const config: Config = {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        sentinel: {
          bg: '#0a0a0f',
          surface: '#111827',
          panel: '#1f2937',
          border: 'rgba(255, 255, 255, 0.1)',
          'border-bright': 'rgba(255, 255, 255, 0.2)',
        },
        neon: {
          cyan: '#06b6d4',
          'cyan-bright': '#22d3ee',
          amber: '#f59e0b',
          red: '#ef4444',
          emerald: '#10b981',
          blue: '#3b82f6',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
        mono: ['JetBrains Mono', 'Fira Code', 'monospace'],
      },
      animation: {
        'pulse-glow': 'pulse-glow 2s ease-in-out infinite',
        'fade-in': 'fade-in 0.5s ease-out forwards',
        'slide-up': 'slide-up 0.4s ease-out forwards',
        'slide-right': 'slide-right 0.3s ease-out forwards',
        'typing-cursor': 'typing-cursor 1s step-end infinite',
        'float': 'float 6s ease-in-out infinite',
        'glow-ring': 'glow-ring 2s ease-in-out infinite',
      },
      keyframes: {
        'pulse-glow': {
          '0%, 100%': { opacity: '1', boxShadow: '0 0 8px currentColor' },
          '50%': { opacity: '0.6', boxShadow: '0 0 20px currentColor' },
        },
        'fade-in': {
          '0%': { opacity: '0', transform: 'translateY(8px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        'slide-up': {
          '0%': { opacity: '0', transform: 'translateY(20px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
        'slide-right': {
          '0%': { opacity: '0', transform: 'translateX(-10px)' },
          '100%': { opacity: '1', transform: 'translateX(0)' },
        },
        'typing-cursor': {
          '0%, 100%': { borderColor: '#22d3ee' },
          '50%': { borderColor: 'transparent' },
        },
        'float': {
          '0%, 100%': { transform: 'translateY(0)' },
          '50%': { transform: 'translateY(-10px)' },
        },
        'glow-ring': {
          '0%, 100%': { boxShadow: '0 0 4px rgba(6, 182, 212, 0.3)' },
          '50%': { boxShadow: '0 0 16px rgba(6, 182, 212, 0.6)' },
        },
      },
      backdropBlur: {
        xs: '2px',
      },
    },
  },
  plugins: [],
};

export default config;
