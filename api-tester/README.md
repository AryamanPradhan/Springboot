# API Tester

Single-page frontend for trying every endpoint (no Postman needed). No build step.

## Run
1. Start the backend (`./mvnw spring-boot:run`, port 8081).
2. Serve this folder (or just double-click `index.html`):
   ```
   cd api-tester
   python -m http.server 5500
   ```
   then open http://localhost:5500
3. Click **Login** (admin@ecom.com / admin123 prefilled). The token is saved and sent automatically.

The backend must allow CORS from this page (see `SecurityConfig`).
