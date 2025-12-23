# How to Run the React Frontend Application

This guide will walk you through running the React application in your web browser.

## Prerequisites

Before starting, make sure you have:

1. **Node.js 16+** installed
   - Check: `node --version`
   - Download: https://nodejs.org/

2. **npm** (comes with Node.js)
   - Check: `npm --version`

3. **Backend API running** on `http://localhost:8080`
   - The React app needs the backend to be running to fetch data

## Step-by-Step Instructions

### Step 1: Navigate to the Frontend Directory

Open your terminal and navigate to the frontend folder:

```bash
cd "/Users/pmakamjr/Eva Class/Mastercard/frontend"
```

### Step 2: Install Dependencies (First Time Only)

If you haven't installed the dependencies yet, run:

```bash
npm install
```

This will install all required packages (React, React Router, Axios, Bootstrap, etc.).

**Note:** This may take a few minutes the first time.

### Step 3: Ensure Backend is Running

Before starting the frontend, make sure your Spring Boot backend is running:

1. **Start Docker services** (if using Docker):
   ```bash
   cd "/Users/pmakamjr/Eva Class/Mastercard"
   docker compose up -d postgres redis mongodb zookeeper kafka
   ```

2. **Start the Spring Boot backend**:
   ```bash
   mvn spring-boot:run
   ```

   Wait until you see: `Started MastercardApplication in X.XXX seconds`

3. **Verify backend is accessible**:
   - Open: http://localhost:8080/swagger-ui.html
   - You should see the Swagger UI

### Step 4: Start the React Development Server

In the frontend directory, run:

```bash
npm start
```

This will:
- Start the React development server
- Automatically open your browser to `http://localhost:3000`
- Enable hot-reloading (changes will refresh automatically)

### Step 5: Access the Application

The application will automatically open in your default browser at:

**http://localhost:3000**

If it doesn't open automatically, manually navigate to this URL in your browser.

## What You'll See

Once the application loads, you'll see:

1. **Navigation Bar** at the top with:
   - Dashboard
   - Cases
   - Transactions

2. **Dashboard Page** showing:
   - Statistics cards (Open Cases, Under Review, Potential Fraud, etc.)
   - Quick action buttons

3. **Cases Page** with:
   - List of fraud cases
   - Filter options
   - Ability to view case details

4. **Transactions Page** with:
   - List of transactions
   - Filter options
   - Ability to create cases from suspicious transactions

## Troubleshooting

### Port 3000 Already in Use

If you see an error about port 3000 being in use:

1. **Option 1:** Stop the other application using port 3000
2. **Option 2:** Use a different port:
   ```bash
   PORT=3001 npm start
   ```
   Then access: http://localhost:3001

### Cannot Connect to Backend API

If you see errors about API connection:

1. **Check backend is running:**
   ```bash
   curl http://localhost:8080/api/cases
   ```

2. **Check CORS configuration:**
   - The backend should allow requests from `http://localhost:3000`
   - CORS config has been added to the backend

3. **Verify API URL:**
   - Check that `REACT_APP_API_URL` in `.env` (if exists) matches your backend URL
   - Default is: `http://localhost:8080/api`

### Module Not Found Errors

If you see module errors:

```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm start
```

### Backend Authentication Errors

For development, the backend has been configured to allow API access without authentication. If you see 401/403 errors:

1. Check the `SecurityConfig.java` file
2. Ensure the `/api/**` endpoints are set to `permitAll()` for development

### Browser Console Errors

Open your browser's Developer Tools (F12) and check:
- **Console tab:** For JavaScript errors
- **Network tab:** For API request failures

## Development Tips

### Hot Reloading

The React app uses hot reloading - any changes you make to the code will automatically refresh in the browser.

### Stopping the Server

To stop the development server:
- Press `Ctrl + C` in the terminal where `npm start` is running

### Building for Production

To create a production build:

```bash
npm run build
```

This creates an optimized build in the `build/` folder that can be deployed to a web server.

## Next Steps

Once the app is running:

1. **Explore the Dashboard** - See overview statistics
2. **View Cases** - Browse and filter fraud cases
3. **View Transactions** - Check transactions and fraud scores
4. **Create Cases** - Create cases from suspicious transactions
5. **Manage Cases** - Update status, assign analysts, add notes

## Quick Reference

| Command | Description |
|---------|-------------|
| `npm install` | Install dependencies (first time) |
| `npm start` | Start development server |
| `npm run build` | Create production build |
| `npm test` | Run tests |

## Support

If you encounter issues:

1. Check the browser console (F12) for errors
2. Check the terminal where `npm start` is running
3. Verify the backend is running and accessible
4. Check the `README.md` in the frontend folder for more details

---

**Happy Coding! 🚀**

