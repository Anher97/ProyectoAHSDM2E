// src/http.js
import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080/',  // Usa la URL completa si no usas el proxy

});

export default api;
