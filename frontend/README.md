ShopFlow Frontend

The ShopFlow frontend is built using React and Vite.

Technology Stack

- React
- Vite
- React Router DOM
- JavaScript

Prerequisites

- Node.js
- npm

Installation

From the frontend directory, run:

npm install

Environment Configuration

Create the required environment files:

- ".env.development" for local development.
- ".env.production" for production deployment.
- ".env.example" as a reference template.

Configure the API base URL:

VITE_API_BASE_URL=http://localhost:8080/api

Never store passwords, private credentials, or secrets in frontend environment variables.

Development

Start the development server:

npm run dev

Production Build

Build the application:

npm run build

Linting

Check code quality:

npm run lint

Source Structure

src/
├── assets/
├── components/
├── context/
├── features/
├── hooks/
├── layouts/
├── pages/
├── services/
├── utils/
├── App.jsx
├── App.css
├── index.css
└── main.jsx

Coding Conventions

See "../docs/frontend-conventions.md" for naming and coding conventions.