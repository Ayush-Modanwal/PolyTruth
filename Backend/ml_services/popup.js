document.addEventListener('DOMContentLoaded', function() {
    const checkBtn = document.getElementById('checkBtn');
    
    checkBtn.addEventListener('click', async () => {
        const text = document.getElementById('newsText').value;
        const resultDiv = document.getElementById('result');
        const btn = document.getElementById('checkBtn');
      
        if (!text) return;
      
        // UI Updates
        btn.innerText = "Analyzing...";
        btn.disabled = true;
        resultDiv.style.display = 'none';
      
        try {
          // --- CONFIGURATION ---
          // CHANGE THESE to match your registered user!
          const USERNAME = "user1"; 
          const PASSWORD = "password";
          
          // Create the Auth Header
          const AUTH_HEADER = 'Basic ' + btoa(USERNAME + ":" + PASSWORD);
          // ---------------------

          // Talk to your LOCAL Java Backend
          const response = await fetch('http://localhost:8080/api/news/verify', {
            method: 'POST',
            headers: { 
              'Content-Type': 'application/json',
              'Authorization': AUTH_HEADER 
            },
            body: JSON.stringify({ content: text, language: 'en' })
          });
      
          if (response.status === 401) {
             throw new Error("Login Failed. Update popup.js with valid credentials.");
          }

          if (!response.ok) {
              throw new Error("Server Error");
          }

          const data = await response.json();
          
          // Display Result
          resultDiv.style.display = 'block';
          const isFake = data.label === 'Fake';
          resultDiv.className = isFake ? 'fake' : 'real';
          
          document.getElementById('resLabel').innerText = isFake ? "LIKELY FAKE" : "LIKELY REAL";
          document.getElementById('resScore').innerText = data.confidence + "%";
          document.getElementById('resMessage').innerText = data.message;
      
        } catch (err) {
          resultDiv.style.display = 'block';
          resultDiv.className = 'fake'; // Use red style for errors
          resultDiv.innerHTML = `<strong>Error</strong><br><small>${err.message}<br>Is Backend Running?</small>`;
        } finally {
          btn.innerText = "Verify Authenticity";
          btn.disabled = false;
        }
    });
});