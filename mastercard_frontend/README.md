# Fraud Detection Portal - Frontend

A modern React application for managing fraud detection cases and transactions.

## Features

- **Dashboard**: Overview of open cases, transactions, and fraud alerts
- **Case Management**: 
  - View and filter cases by status, assignee, date range
  - View case details
  - Change case status
  - Assign cases to analysts
  - Add notes to cases
- **Transaction Management**:
  - View and filter transactions
  - View transaction details
  - Create cases from suspicious transactions
- **Modern UI**: Built with Bootstrap 5 and React Router

## Prerequisites

- Node.js 16+ and npm
- Backend API running on http://localhost:8080 (or configure via environment variables)

## Installation

```bash
cd frontend
npm install
```

## Configuration

Create a `.env` file in the `frontend` directory:

```env
REACT_APP_API_URL=http://localhost:8080/api
```

## Running the Application

```bash
npm start
```

The application will start on http://localhost:3000

## Building for Production

```bash
npm run build
```

This creates an optimized production build in the `build` folder.

## Project Structure

```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── components/
│   │   ├── Dashboard.jsx          # Dashboard with statistics
│   │   ├── CaseList.jsx          # List of cases with filters
│   │   ├── CaseDetail.jsx        # Case detail view with actions
│   │   ├── TransactionList.jsx   # List of transactions
│   │   └── TransactionDetail.jsx # Transaction detail view
│   ├── services/
│   │   └── api.js                # API service layer
│   ├── App.js                    # Main app component with routing
│   ├── App.css                   # App-specific styles
│   ├── index.js                  # Entry point
│   └── index.css                 # Global styles
├── package.json
└── README.md
```

## API Integration

The frontend communicates with the backend API through the `api.js` service layer. All API calls are configured to use the base URL from environment variables.

### Available Services

- `caseService`: Case management operations
- `transactionService`: Transaction operations

## Features in Detail

### Case Management

- **List View**: Filter cases by status, assignee, team, and date range
- **Detail View**: View complete case information
- **Status Updates**: Change case status with comments
- **Assignment**: Assign cases to analysts
- **Notes**: Add internal or external notes to cases

### Transaction Management

- **List View**: Filter transactions by card token, date range, and fraud status
- **Detail View**: View complete transaction information including fraud scores
- **Case Creation**: Create fraud cases directly from suspicious transactions

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Development

The app uses:
- React 17
- React Router 6
- Axios for HTTP requests
- Bootstrap 5 for UI components

## Troubleshooting

### API Connection Issues

If you're having trouble connecting to the backend:

1. Ensure the backend is running on the configured port
2. Check CORS settings in the backend
3. Verify the `REACT_APP_API_URL` environment variable

### Build Issues

If you encounter build errors:

```bash
rm -rf node_modules package-lock.json
npm install
npm start
```

## License

This project is part of the Mastercard Fraud Detection System.

