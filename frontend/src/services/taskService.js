import axios from "axios";

const BASE_URL = "http://localhost:8080/tasks";

export const getTasksByUserId = (userId) => {
    return axios.get(`${BASE_URL}/user/${userId}`);
};