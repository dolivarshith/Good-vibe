document.addEventListener('DOMContentLoaded', () => {
    // Initialize icons
    lucide.createIcons();

    const moodBtns = document.querySelectorAll('.mood-btn');
    const container = document.getElementById('recommendations-container');
    const title = document.getElementById('results-title');

    // Mood labels mapping for titles
    const moodTitles = {
        '😊': 'Your Happy Mix',
        '😢': 'Sad & Somber',
        '🎶': 'Your Chill Mix',
        '🚀': 'Hype Mode: ON',
        '🔥': 'Workout Anthems'
    };

    // Color palettes by mood to dynamically adjust the UI background
    const moodColors = {
        '😊': { c1: '#f59e0b', c2: '#fbbf24', c3: '#fcd34d' }, // yellows
        '😢': { c1: '#3b82f6', c2: '#1d4ed8', c3: '#93c5fd' }, // blues
        '🎶': { c1: '#6366f1', c2: '#8b5cf6', c3: '#ec4899' }, // purples (default)
        '🚀': { c1: '#ef4444', c2: '#b91c1c', c3: '#fca5a5' }, // reds
        '🔥': { c1: '#ea580c', c2: '#dc2626', c3: '#f97316' }  // oranges
    };

    // Handle clicks
    moodBtns.forEach(btn => {
        btn.addEventListener('click', (e) => {
            // Remove active class from all
            moodBtns.forEach(b => b.classList.remove('active'));
            // Add to clicked
            const target = e.currentTarget;
            target.classList.add('active');

            const mood = target.getAttribute('data-mood');
            fetchRecommendations(mood);
            
            // UI Updates
            updateBackgroundTheme(mood);
            title.textContent = moodTitles[mood] || 'Your Mix';
        });
    });

    function updateBackgroundTheme(mood) {
        const colors = moodColors[mood];
        if (colors) {
            document.documentElement.style.setProperty('--gradient-1', colors.c1);
            document.documentElement.style.setProperty('--gradient-2', colors.c2);
            document.documentElement.style.setProperty('--gradient-3', colors.c3);
        }
    }

    async function fetchRecommendations(mood) {
        // Show loading state
        container.innerHTML = `
            <div class="loading-state">
                <div class="spinner"></div>
                <p>Curating your vibe...</p>
            </div>
        `;

        try {
            // Encode the emoji properly for query parameter
            const encodedMood = encodeURIComponent(mood);
            // Fetch from our local Java backend
            const response = await fetch(`http://localhost:8080/api/recommend?mood=${encodedMood}`);
            
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }

            const data = await response.json();
            
            // Artificial delay to show off cool spinner
            setTimeout(() => {
                renderCards(data);
            }, 600);
            
        } catch (error) {
            console.error('Failure fetching data:', error);
            container.innerHTML = `
                <div class="loading-state">
                    <p>Failed to load vibe. Server might be down!</p>
                </div>
            `;
        }
    }

    function renderCards(tracks) {
        container.innerHTML = ''; // clear loading
        
        if (tracks.length === 0) {
            container.innerHTML = `<p style="color:var(--text-secondary)">No tracks found for this mood.</p>`;
            return;
        }

        tracks.forEach((track, index) => {
            // animate entry with increasing delay
            const card = document.createElement('div');
            card.className = 'track-card';
            card.style.animation = `float 0.5s ease-out forwards`;
            card.style.animationDelay = `${index * 0.1}s`;
            
            card.innerHTML = `
                <div class="card-image-wrapper">
                    <img src="${track.image}" alt="${track.title} Cover" class="card-image">
                    <button class="play-btn">
                        <i data-lucide="play" fill="currentColor"></i>
                    </button>
                </div>
                <div class="card-info">
                    <h3 class="card-title">${track.title}</h3>
                    <p class="card-desc">${track.description}</p>
                </div>
            `;
            
            container.appendChild(card);
        });

        // Re-initialize icons for newly added DOM elements
        lucide.createIcons();
    }

    // Load initial chill mood
    fetchRecommendations('🎶');
});
