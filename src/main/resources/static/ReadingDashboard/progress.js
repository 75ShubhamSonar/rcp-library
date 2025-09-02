class ProgressTracker {
    constructor() {
        this.currentProgress = 0;
        this.totalPages = 250;
        this.readingSession = {
            startTime: Date.now(),
            pagesRead: new Set(),
            timeSpent: 0
        };
        this.init();
    }

    init() {
        this.loadProgress();
        this.startTimeTracking();
    }

    updateProgress(currentPage) {
        this.readingSession.pagesRead.add(currentPage);
        this.currentProgress = Math.floor((this.readingSession.pagesRead.size / this.totalPages) * 100);
        
        // Update UI
        const progressFill = document.getElementById('progressFill');
        const progressText = document.getElementById('progressText');
        
        if (progressFill) {
            progressFill.style.width = `${this.currentProgress}%`;
        }
        
        if (progressText) {
            progressText.textContent = `${this.currentProgress}% Complete`;
        }

        // Save progress
        this.saveProgress();
    }

    saveProgress() {
        const progressData = {
            currentPage: window.reader ? window.reader.currentPage : 1,
            pagesRead: Array.from(this.readingSession.pagesRead),
            progress: this.currentProgress,
            lastRead: Date.now(),
            timeSpent: this.readingSession.timeSpent
        };

        localStorage.setItem('reading-progress', JSON.stringify(progressData));
        
        // Simulate server sync
        this.syncToServer(progressData);
    }

    loadProgress() {
        const savedProgress = localStorage.getItem('reading-progress');
        if (savedProgress) {
            try {
                const data = JSON.parse(savedProgress);
                this.readingSession.pagesRead = new Set(data.pagesRead || []);
                this.currentProgress = data.progress || 0;
                this.readingSession.timeSpent = data.timeSpent || 0;

                // Update UI immediately
                this.updateProgressDisplay();

                // Resume from last page
                if (data.currentPage && window.reader) {
                    setTimeout(() => {
                        window.reader.goToPage(data.currentPage);
                    }, 1000);
                }
            } catch (e) {
                console.error('Error loading progress:', e);
            }
        }
    }

    updateProgressDisplay() {
        const progressFill = document.getElementById('progressFill');
        const progressText = document.getElementById('progressText');
        
        if (progressFill) {
            progressFill.style.width = `${this.currentProgress}%`;
        }
        
        if (progressText) {
            progressText.textContent = `${this.currentProgress}% Complete`;
        }
    }

    startTimeTracking() {
        setInterval(() => {
            // Only track time when document is visible
            if (!document.hidden) {
                this.readingSession.timeSpent += 1000; // 1 second
            }
        }, 1000);

        // Save progress periodically
        setInterval(() => {
            this.saveProgress();
        }, 30000); // Every 30 seconds
    }

    syncToServer(data) {
        // Simulate server API call
        console.log('Syncing progress to server:', data);
        
        // In a real implementation, this would be:
        // fetch('/api/progress', {
        //     method: 'POST',
        //     headers: { 'Content-Type': 'application/json' },
        //     body: JSON.stringify(data)
        // });
    }

    getReadingStats() {
        const totalMinutes = Math.floor(this.readingSession.timeSpent / 60000);
        const avgTimePerPage = this.readingSession.pagesRead.size > 0 
            ? Math.floor(totalMinutes / this.readingSession.pagesRead.size) 
            : 0;

        return {
            totalPages: this.totalPages,
            pagesRead: this.readingSession.pagesRead.size,
            progress: this.currentProgress,
            timeSpent: totalMinutes,
            avgTimePerPage: avgTimePerPage,
            sessionStart: new Date(this.readingSession.startTime).toLocaleString()
        };
    }

    resetProgress() {
        this.readingSession.pagesRead.clear();
        this.currentProgress = 0;
        this.readingSession.timeSpent = 0;
        localStorage.removeItem('reading-progress');
        this.updateProgressDisplay();
    }
}

// Initialize progress tracker
document.addEventListener('DOMContentLoaded', () => {
    window.progressTracker = new ProgressTracker();
});