import express from 'express';
import cors from 'cors';

const app = express();
const PORT = 8082;

// Enable CORS - THIS FIXES THE FETCH ERROR
app.use(cors({
    origin: ["http://localhost:8082", "http://127.0.0.1:8082"],
    credentials: true
}));

app.use(express.json());

// Sample data
let portfolios = [
    {
        id: "1",
        name: "Retirement Fund",
        description: "Long term retirement savings",
        type: "Income",
        createdAt: new Date().toISOString()
    }
];

// Routes
app.get('/api/portfolios', (req, res) => {
    res.json({ success: true, data: portfolios });
});

app.post('/api/portfolios', (req, res) => {
    try {
        const { name, description, type } = req.body;
        
        console.log('Creating portfolio:', { name, description, type });
        
        if (!name) {
            return res.status(400).json({ 
                success: false, 
                error: 'Portfolio name is required' 
            });
        }

        const newPortfolio = {
            id: (portfolios.length + 1).toString(),
            name,
            description: description || '',
            type: type || 'Growth',
            createdAt: new Date().toISOString()
        };

        portfolios.push(newPortfolio);
        
        res.status(201).json({
            success: true,
            message: 'Portfolio created successfully',
            data: newPortfolio
        });
        
    } catch (error) {
        console.error('Server error:', error);
        res.status(500).json({ 
            success: false, 
            error: 'Internal server error: ' + error.message 
        });
    }
});

// Test route
app.get('/api/health', (req, res) => {
    res.json({ 
        success: true, 
        message: 'Server is running!',
        timestamp: new Date().toISOString()
    });
});

app.listen(PORT, '0.0.0.0', () => {
    console.log(`✅ Backend Server running on http://localhost:${PORT}`);
    console.log(`✅ Health check: http://localhost:${PORT}/api/health`);
});