/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      fontFamily: { sans: ['Inter', 'ui-sans-serif', 'system-ui', 'sans-serif'] },
      colors: {
        ink: '#163849',
        sea: '#148677',
        mint: '#dcf4e9',
        mist: '#f4f7f8',
        muted: '#6e8290',
      },
      boxShadow: { soft: '0 12px 48px rgba(24,54,70,.07)' },
      borderRadius: { '3xl': '1.6rem' },
    },
  },
  plugins: [],
};
