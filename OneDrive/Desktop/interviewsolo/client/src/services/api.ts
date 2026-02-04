import axios from 'axios';

const API_URL = 'http://localhost:5000/api';

export const analyzeSpeech = async (transcript: string) => {
    const response = await axios.post(`${API_URL}/analyze-speech`, { transcript });
    return response.data;
};

export const generateFeedback = async (metrics: any, transcript: string) => {
    const response = await axios.post(`${API_URL}/generate-feedback`, { metrics, transcript });
    return response.data;
};
