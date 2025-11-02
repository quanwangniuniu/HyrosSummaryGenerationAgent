# AI Report Summary Generation - Frontend

This is the frontend application for the AI Report Summary Generation platform, built with Next.js and TypeScript.

## Features

- **Modern UI**: Built with Next.js 15 and Tailwind CSS
- **TypeScript**: Full TypeScript support with strict mode enabled
- **Responsive Design**: Mobile-first responsive design
- **Code Quality**: ESLint and Prettier configured for consistent code formatting

## Project Structure

```
frontend/
├── pages/           # Application routes (Pages Router)
│   ├── index.tsx    # Home page
│   ├── login.tsx    # Login page
│   ├── dashboard.tsx # Dashboard page
│   ├── _app.tsx     # App wrapper
│   └── _document.tsx # Document wrapper
├── components/      # Reusable UI components
│   └── Layout.tsx   # Global layout component
├── styles/          # Global styles and CSS modules
│   └── globals.css  # Global styles with Tailwind
├── public/          # Static assets
└── Dockerfile       # Docker configuration
```

## Getting Started

### Prerequisites

- Node.js 18 or higher
- npm or yarn package manager

### Installation

1. Install dependencies:
```bash
npm install
```

2. Run the development server:
```bash
npm run dev
```

3. Open [http://localhost:3000](http://localhost:3000) with your browser to see the result.

### Available Scripts

- `npm run dev` - Start development server with Turbopack
- `npm run build` - Build the application for production
- `npm run start` - Start the production server
- `npm run lint` - Run ESLint for code quality checks
- `npm run format` - Format code with Prettier
- `npm run format:check` - Check code formatting without making changes

## Pages

- **Home (`/`)**: Landing page with feature overview and navigation
- **Login (`/login`)**: Authentication page with form handling
- **Dashboard (`/dashboard`)**: Main application dashboard with reports and analytics

## Development

### Code Quality

This project uses:
- **ESLint**: For code linting and quality checks
- **Prettier**: For consistent code formatting
- **TypeScript**: For type safety and better development experience

### Styling

The project uses Tailwind CSS for styling with:
- Responsive design utilities
- Custom color scheme
- Component-based styling approach

## Docker

To run the application using Docker:

```bash
# Build the Docker image
docker build -t ai-summary-frontend .

# Run the container
docker run -p 3000:3000 ai-summary-frontend
```

## Contributing

1. Follow the existing code style and formatting
2. Run `npm run lint` and `npm run format` before committing
3. Ensure all TypeScript types are properly defined
4. Test your changes thoroughly

## License

This project is part of the AI Report Summary Generation platform.
