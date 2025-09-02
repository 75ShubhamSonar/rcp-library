class ThemeManager {
    constructor() {
        this.currentTheme = 'normal';
        this.themes = ['normal', 'dark', 'sepia'];
        this.init();
    }

    init() {
        this.bindEvents();
        this.loadSavedTheme();
    }

    bindEvents() {
        // Theme buttons
        document.getElementById('normalTheme').addEventListener('click', () => this.setTheme('normal'));
        document.getElementById('darkTheme').addEventListener('click', () => this.setTheme('dark'));
        document.getElementById('sepiaTheme').addEventListener('click', () => this.setTheme('sepia'));
        
        // Theme toggle button
        document.getElementById('themeToggle').addEventListener('click', () => this.cycleTheme());
    }

    setTheme(theme) {
        if (!this.themes.includes(theme)) return;

        // Remove current theme class
        document.body.className = document.body.className.replace(/theme-\w+/g, '');
        
        // Add new theme class
        document.body.classList.add(`theme-${theme}`);
        
        this.currentTheme = theme;
        
        // Update active theme button
        document.querySelectorAll('.theme-btn').forEach(btn => btn.classList.remove('active'));
        document.getElementById(`${theme}Theme`).classList.add('active');
        
        // Update theme toggle icon
        const toggleBtn = document.getElementById('themeToggle');
        const icons = { normal: '☀️', dark: '🌙', sepia: '📜' };
        toggleBtn.textContent = icons[theme];
        
        // Save theme preference
        localStorage.setItem('preferred-theme', theme);
        
        // Re-render current page to apply theme
        if (window.reader) {
            setTimeout(() => window.reader.renderCurrentPage(), 100);
        }
    }

    cycleTheme() {
        const currentIndex = this.themes.indexOf(this.currentTheme);
        const nextIndex = (currentIndex + 1) % this.themes.length;
        this.setTheme(this.themes[nextIndex]);
    }

    loadSavedTheme() {
        const savedTheme = localStorage.getItem('preferred-theme');
        if (savedTheme && this.themes.includes(savedTheme)) {
            this.setTheme(savedTheme);
        } else {
            this.setTheme('normal');
        }
    }

    getCurrentTheme() {
        return this.currentTheme;
    }
}

// Initialize theme manager
document.addEventListener('DOMContentLoaded', () => {
    window.themeManager = new ThemeManager();
});