const express = require('express');
const router = express.Router();
const { analyzeItemMatch } = require('../services/aiMatchingService');

// Health check
router.get('/health', (req, res) => {
  res.json({ status: 'OK', timestamp: new Date().toISOString() });
});

// AI Match endpoint
router.post('/match', async (req, res) => {
  try {
    const { lostItem, foundItem } = req.body;
    if (!lostItem || !foundItem) {
      return res.status(400).json({ error: 'Both lostItem and foundItem are required.' });
    }
    const matchResult = await analyzeItemMatch(lostItem, foundItem);
    res.json(matchResult);
  } catch (error) {
    console.error('Match endpoint error:', error);
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;
