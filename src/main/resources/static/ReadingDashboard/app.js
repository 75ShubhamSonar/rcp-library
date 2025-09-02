  class SecureEbookApp {
    constructor() {
        this.isInitialized = false;
        this.components = {};
        this.init();
    }

    async init() {
        
             this.showLoadingScreen();
             
            
            this.hideLoadingScreen();
            
            this.initializeComponents();
            
            await this.simulateServerConnection();
            
            this.setupGlobalHandlers();
            
    }

    showLoadingScreen() {
        const loadingScreen = document.getElementById('loadingScreen');
        const app = document.getElementById('app');
        
        loadingScreen.classList.remove('hidden');
        app.classList.add('hidden');
    }

    hideLoadingScreen() {
        const loadingScreen = document.getElementById('loadingScreen');
        const app = document.getElementById('app');
        
        setTimeout(() => {
            loadingScreen.classList.add('hidden');
            app.classList.remove('hidden');
        }, 2000);
    }

    async simulateServerConnection() {
        // Simulate server connection and authentication
        return new Promise(resolve => {
            setTimeout(() => {
                console.log('Server connection established');
                resolve();
            }, 1500);
        });
    }

    initializeComponents() {
        // Components are already initialized in their respective files
        // This is where we would coordinate between them if needed
        
        // Store references for easy access
        this.components = {
            security: window.security,
            watermark: window.watermark,
            reader: window.reader,
            theme: window.themes,
            progress: window.progress
        };
    }

    setupGlobalHandlers() {
        // Settings button
        document.getElementById('settingsBtn').addEventListener('click', () => {
            this.showSettings();
        });

        // Handle window beforeunload
        window.addEventListener('beforeunload', (e) => {
            if (this.components.progress) {
                this.components.progress.saveProgress();
            }
        });

        // Handle app errors
        window.addEventListener('error', (e) => {
            console.error('Application error:', e);
            if (this.components.security) {
                this.components.security.showSecurityWarning('Application error detected');
            }
        });

        // Prevent drag and drop
        document.addEventListener('dragover', e => e.preventDefault());
        document.addEventListener('drop', e => e.preventDefault());
        
        // Additional security measures
        this.setupSecurityHandlers();
    }

    setupSecurityHandlers() {
        // Prevent image dragging
        document.addEventListener('dragstart', (e) => {
            e.preventDefault();
            return false;
        });

        // Monitor for suspicious activity
        let clickCount = 0;
        let clickTimer;
        
        document.addEventListener('click', () => {
            clickCount++;
            clearTimeout(clickTimer);
            
            clickTimer = setTimeout(() => {
                if (clickCount > 20) { // Suspicious rapid clicking
                    if (this.components.security) {
                        this.components.security.showSecurityWarning('Suspicious activity detected');
                    }
                }
                clickCount = 0;
            }, 5000);
        });
    }

    showSettings() {
        // Create settings modal dynamically
        const modal = document.createElement('div');
        modal.className = 'modal';
        modal.innerHTML = `
            <div class="modal-content">
                <h2>Settings</h2>
                <div style="text-align: left; margin: 20px 0;">
                    <h3>Reading Statistics</h3>
                    <div id="statsDisplay"></div>
                </div>
                <div style="margin: 20px 0;">
                    <button id="exportProgress" class="btn btn-primary" style="margin-right: 10px;">Export Progress</button>
                    <button id="resetProgress" class="btn" style="background: var(--danger-color); color: white;">Reset Progress</button>
                </div>
                <button id="closeSettings" class="btn btn-primary">Close</button>
            </div>
        `;

        document.body.appendChild(modal);

        // Display stats
        if (this.components.progress) {
            const stats = this.components.progress.getReadingStats();
            document.getElementById('statsDisplay').innerHTML = `
                <p><strong>Total Pages:</strong> ${stats.totalPages}</p>
                <p><strong>Pages Read:</strong> ${stats.pagesRead}</p>
                <p><strong>Progress:</strong> ${stats.progress}%</p>
                <p><strong>Time Spent:</strong> ${stats.timeSpent} minutes</p>
                <p><strong>Average Time/Page:</strong> ${stats.avgTimePerPage} minutes</p>
                <p><strong>Session Started:</strong> ${stats.sessionStart}</p>
            `;
        }

        // Event handlers
        document.getElementById('closeSettings').addEventListener('click', () => {
            document.body.removeChild(modal);
        });

        document.getElementById('exportProgress').addEventListener('click', () => {
            this.exportProgress();
        });

        document.getElementById('resetProgress').addEventListener('click', () => {
            if (confirm('Are you sure you want to reset all progress? This cannot be undone.')) {
                if (this.components.progress) {
                    this.components.progress.resetProgress();
                }
                document.body.removeChild(modal);
            }
        });
    }

    exportProgress() {
        if (!this.components.progress) return;

        const stats = this.components.progress.getReadingStats();
        const data = {
            student: {
                name: 'John Doe',
                rollNo: 'CS2024001',
                email: 'john.doe@university.edu'
            },
            book: {
                title: 'Advanced Computer Science',
                author: 'Dr. Jane Smith'
            },
            progress: stats,
            exportDate: new Date().toISOString()
        };

        const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'reading-progress.json';
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
    }

    showError(message) {
        const errorModal = document.createElement('div');
        errorModal.className = 'modal';
        errorModal.innerHTML = `
            <div class="modal-content">
                <h2 style="color: var(--danger-color);">⚠️ Error</h2>
                <p>${message}</p>
                <button onclick="location.reload()" class="btn btn-primary">Reload Application</button>
            </div>
        `;
        document.body.appendChild(errorModal);
    }
}

// Initialize app when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.secureEbookApp = new SecureEbookApp();
});