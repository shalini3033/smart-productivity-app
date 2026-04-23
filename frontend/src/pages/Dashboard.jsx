import {useNavigate} from "react-router-dom";
import { useEffect, useState } from "react";
import axios from "axios";
import "./Dashboard.css";

function Dashboard() {
  const navigate = useNavigate();
  const token = localStorage.getItem("token");

  const handleLogout =()=>{
    localStorage.removeItem("isLoggedIn");
    localStorage.removeItem("token");
    navigate("/login");
  }

  const [tasks, setTasks] = useState([]);
  useEffect(() => {

  if (!token) {
    navigate("/login");
    return;
  }
console.log("Token:", token);
  const fetchTasks = async () => {

    try {

      const response = await axios.get(
        "http://localhost:8080/tasks/",
        { headers: {
          Authorization: "Bearer " + token
    }
  }
      );

      setTasks(response.data);

    } catch (error) {

      console.error("Error fetching tasks:", error);

    }

  };

  fetchTasks();

}, [token,navigate]);

const [title, setTitle] = useState("");
const [description, setDescription] = useState("");

const addTask = async () => {

  try {

    const response = await axios.post(
      "http://localhost:8080/tasks/add",
      {
        title: title,
        description: description
      },
      {
    headers: {
      Authorization: "Bearer " + token
    }
  }
    );

    // Add new task to UI immediately
    setTasks(prev => [...prev, response.data]);

    // Clear input fields
    setTitle("");
    setDescription("");

  } catch (error) {

    console.error("Error adding task:", error);

  }
};
const deleteTask = async (taskId) => {

  try {

    await axios.delete(
      `http://localhost:8080/tasks/delete/${taskId}`,
      {
    headers: {
      Authorization: "Bearer " + token
    }
  }
    );

    // Remove task from UI
    setTasks(prev =>
      prev.filter(task => task.id !== taskId)
    );

  } catch (error) {

    console.error("Error deleting task:", error);

  }

};
const [editingTaskId, setEditingTaskId] = useState(null);
const [editTitle, setEditTitle] = useState("");
const [editDescription, setEditDescription] = useState("");

const updateTask = async (taskId) => {
  try {

    const response = await axios.put(
      `http://localhost:8080/tasks/update/${taskId}`,
      {
        title: editTitle,
        description: editDescription
      },
      {
    headers: {
      Authorization: "Bearer " + token
    }
  }
    );

    // Update UI list
    setTasks(prev =>
      prev.map(task =>
        task.id === taskId
          ? response.data
          : task
      )
    );

    // Exit edit mode
    setEditingTaskId(null);

  } catch (error) {

    console.error("Error updating task:", error);

  }
}
  return (
  <div className="dashboard-container">
    <h2>Welcome to your Dashboard!</h2>
    <button onClick={handleLogout}>Logout</button>

     <div>
   
    <h2>My Tasks</h2>

    {tasks.length === 0 ? (

      <p>No tasks found</p>

    ) : (

tasks.map(task => (

  <div key={task.id} className="task-card">

    {editingTaskId === task.id ? (

      <div>

        <input
          type="text"
          value={editTitle}
          onChange={(e) =>
            setEditTitle(e.target.value)
          }
        />

        <br />

        <textarea
          value={editDescription}
          onChange={(e) =>
            setEditDescription(e.target.value)
          }
        />

        <br />

        <button
          onClick={() =>
            updateTask(task.id)
          }
        >
          Save
        </button>

      </div>

    ) : (

      <div>

        <h3 className="task-title">{task.title}</h3>

        <p className="task-desc">{task.description} </p>
<div className="task-buttons">
        <button
          onClick={() => {
            setEditingTaskId(task.id);
            setEditTitle(task.title);
            setEditDescription(task.description);
          }}
        >
          Edit
        </button>

        <button
          onClick={() =>
            deleteTask(task.id)
          }
        >
          Delete
        </button>
</div>
      </div>

    )}

  </div>

))

    )}

  </div>
<div className="add-task-form">
  <h2>Add New Task</h2>

<input
  type="text"
  placeholder="Task Title"
  value={title}
  onChange={(e) => setTitle(e.target.value)}
/>

<br />

<textarea
  placeholder="Task Description"
  value={description}
  onChange={(e) => setDescription(e.target.value)}
/>

<br />

<button onClick={addTask}>
  Add Task
</button>
</div>
    </div>
  );
}

export default Dashboard;
