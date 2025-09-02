class SecurityManager {
    constructor() {
        this.isRecording = false;
       
        this.warningCount = 0;
        this.maxWarnings = 3;
        this.init();
    }

    init() {
        this.disableRightClick();
        this.disableTextSelection();
        this.disableKeyboardShortcuts();
        this.detectScreenRecording();
        this.startSessionTimer();
        this.setupVisibilityChange();
    }

    disableRightClick() {
        document.addEventListener('contextmenu', (e) => {
            e.preventDefault();
            this.showSecurityWarning('Right-click is disabled for content protection');
            return false;
        });
    }

    disableTextSelection() {
        document.addEventListener('selectstart', (e) => {
            if (!e.target.closest('.control-group')) {
                e.preventDefault();
                return false;
            }
        });
    }

    disableKeyboardShortcuts() {
        document.addEventListener('keydown', (e) => {
            // Disable common shortcuts
            const forbidden = [
                'F12', // Dev tools
                'F5',  // Refresh
                'Control+Shift+I', // Dev tools
                'Control+Shift+J', // Console
                'Control+U',       // View source
                'Control+S',       // Save
                'Control+P',       // Print
                'Control+A',       // Select all
                'Control+C',       // Copy
                'Control+V',       // Paste
                'Control+X',       // Cut
                'Control+R',       // Refresh
                'Alt+F4',          // Close
                'PrintScreen',     // Screenshot
                'Control+PrintScreen' // Screenshot
				'Shift+S'
            ];

            const key = e.key;
            const ctrl = e.ctrlKey;
            const alt = e.altKey;
            const shift = e.shiftKey;

            // Check for forbidden combinations
            if (
                key === 'F12' ||
                key === 'F5' ||
                key === 'PrintScreen' ||
                (ctrl && shift && (key === 'I' || key === 'J')) ||
                (ctrl && (key === 'u' || key === 'U')) ||
                (ctrl && (key === 's' || key === 'S')) ||
                (ctrl && (key === 'p' || key === 'P')) ||
                (ctrl && (key === 'a' || key === 'A')) ||
                (ctrl && (key === 'c' || key === 'C')) ||
                (ctrl && (key === 'v' || key === 'V')) ||
                (ctrl && (key === 'x' || key === 'X')) ||
                (ctrl && (key === 'r' || key === 'R')) ||
                (alt && key === 'F4')
				( shift && (key === 's' || key === 'S')) ||
            ) {
                e.preventDefault();
                this.showSecurityWarning(`Keyboard shortcut ${key} is disabled for security`);
                return false;
            }
        });
    }

    detectScreenRecording() {
        // Check for screen capture API usage
        if (navigator.mediaDevices && navigator.mediaDevices.getDisplayMedia) {
            const originalGetDisplayMedia = navigator.mediaDevices.getDisplayMedia;
            navigator.mediaDevices.getDisplayMedia = (...args) => {
                this.handleScreenRecordingDetected();
                return originalGetDisplayMedia.apply(navigator.mediaDevices, args);
            };
        }

        // Monitor for screen recording indicators
        setInterval(() => {
            this.checkScreenRecordingStatus();
        }, 2000);
    }

    checkScreenRecordingStatus() {
        // Simulate screen recording detection
        const indicator = document.getElementById('screenRecordingStatus');
        
        // Random chance of detecting suspicious activity for demo
        if (Math.random() < 0.001) {
            this.handleScreenRecordingDetected();
        }
    }

    handleScreenRecordingDetected() {
        this.isRecording = true;
        const indicator = document.getElementById('screenRecordingStatus');
        indicator.textContent = '⚠️ Detected';
        indicator.className = 'security-value danger';
        
        this.showSecurityWarning('Screen recording detected! Content access may be restricted.');
        this.warningCount++;
        
        if (this.warningCount >= this.maxWarnings) {
            this.lockContent();
        }
    }

    startSessionTimer() {
        setInterval(() => {
            const elapsed = Math.floor((Date.now() - this.sessionStartTime) / 1000);
            const minutes = Math.floor(elapsed / 60);
            const seconds = elapsed % 60;
            
            const timer = document.getElementById('sessionTimer');
            if (timer) {
                timer.textContent = `${Math.max(0, 30 - minutes)}:${String(Math.max(0, 60 - seconds)).padStart(2, '0')}`;
                
                // Session timeout warning
                if (elapsed > 1800) { // 30 minutes
                    this.showSecurityWarning('Session will expire soon. Please save your progress.');
                }
            }
        }, 1000);
    }

    setupVisibilityChange() {
        document.addEventListener('visibilitychange', () => {
            if (document.hidden) {
                // Clear sensitive content when tab is hidden
                this.clearCanvas();
            } else {
                // Reload content when tab is visible
                if (window.reader) {
                    window.reader.renderCurrentPage();
                }
            }
        });
    }

    clearCanvas() {
        const canvas = document.getElementById('contentCanvas');
        if (canvas) {
            const ctx = canvas.getContext('2d');
            ctx.clearRect(0, 0, canvas.width, canvas.height);
        }
    }

    showSecurityWarning(message) {
        const modal = document.getElementById('securityModal');
        const messageEl = document.getElementById('securityMessage');
        
        messageEl.textContent = message;
        modal.classList.remove('hidden');
        
        // Auto-hide after 3 seconds
        setTimeout(() => {
            modal.classList.add('hidden');
        }, 3000);
    }

    lockContent() {
        const reader = document.querySelector('.reader-content');
        if (reader) {
            reader.innerHTML = `
                <div style="display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; text-align: center; color: var(--danger-color);">
                    <h2>🔒 Content Locked</h2>
                    <p>Multiple security violations detected.</p>
                    <p>Please contact your administrator.</p>
                </div>
            `;
        }
    }
}

// Initialize security when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.security = new SecurityManager();
    
    // Close modal handler
    document.getElementById('closeModal').addEventListener('click', () => {
        document.getElementById('securityModal').classList.add('hidden');
    });
});