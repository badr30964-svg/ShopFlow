# ShopFlow Frontend Coding Conventions

## 1. Folder Naming
- Use lowercase names for folders.
- Keep folders organised by responsibility.

## 2. React Components
- Use PascalCase for component filenames.
- Example: ProductCard.jsx, Sidebar.jsx.

## 3. Pages
- Use PascalCase and end page filenames with Page.
- Example: LoginPage.jsx, ProductsPage.jsx.

## 4. Hooks
- Custom hooks must start with "use".
- Use camelCase.
- Example: useAuth.js, useProducts.js.

## 5. Services
- Use camelCase for service filenames.
- Example: apiConfig.js, authService.js, productService.js.

## 6. Utilities
- Use camelCase for utility filenames.
- Example: formatCurrency.js, validateEmail.js.

## 7. Variables and Functions
- Use camelCase.
- Example: productName, calculateTotal().

## 8. Constants
- Use UPPER_SNAKE_CASE for global constants.
- Example: API_BASE_URL.

## 9. Environment Variables
- Use VITE_ prefix for frontend environment variables.
- Never store secrets or private credentials in frontend environment files.
