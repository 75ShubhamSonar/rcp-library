class WatermarkManager {
    constructor() {
        this.watermarks = [];
        this.studentInfo = {
            name: /*[[${user.name}]]*/ "Default Name",
            rollNo: 'CS2024001',
            email: /*[[${user.email}]]*/ "default@example.com",
            ipAddress: '192.168.1.100',
            timestamp: new Date().toLocaleString()
        };
        this.positions = [
            { top: '10%', left: '10%' },
            { top: '10%', right: '10%' },
            { top: '50%', left: '50%', transform: 'translate(-50%, -50%)' },
            { top: '90%', left: '10%' },
            { top: '90%', right: '10%' },
            { top: '30%', left: '80%' },
            { top: '70%', left: '20%' },
            { top: '20%', right: '30%' }
        ];
        this.currentPositionIndex = 0;
        this.init();
    }

    init() {
        this.createInitialWatermarks();
        this.startPositionRotation();
        this.startTimestampUpdate();
    }

    createInitialWatermarks() {
        const overlay = document.getElementById('watermarkOverlay');
        if (!overlay) return;

        // Create multiple watermark elements
        for (let i = 0; i < 3; i++) {
            const watermark = document.createElement('div');
            watermark.className = 'watermark-item';
            watermark.style.cssText = `
                position: absolute;
                color: rgba(128, 128, 128, 0.15);
                font-size: 12px;
                font-family: monospace;
                pointer-events: none;
                z-index: 15;
                transform: rotate(-15deg);
                white-space: nowrap;
                transition: all 2s ease-in-out;
            `;
            
            overlay.appendChild(watermark);
            this.watermarks.push(watermark);
        }

        this.updateWatermarkContent();
        this.updateWatermarkPositions();
    }

    updateWatermarkContent() {
        const content = [
            `${this.studentInfo.name} | ${this.studentInfo.rollNo}`,
            `${this.studentInfo.email}`,
            `IP: ${this.studentInfo.ipAddress} | ${this.studentInfo.timestamp}`
        ];

        this.watermarks.forEach((watermark, index) => {
            if (content[index]) {
                watermark.textContent = content[index];
            }
        });
    }

    updateWatermarkPositions() {
        this.watermarks.forEach((watermark, index) => {
            const positionIndex = (this.currentPositionIndex + index) % this.positions.length;
            const position = this.positions[positionIndex];
            
            // Clear previous positioning
            watermark.style.top = '';
            watermark.style.left = '';
            watermark.style.right = '';
            watermark.style.bottom = '';
            watermark.style.transform = 'rotate(-15deg)';
            
            // Apply new position
            Object.keys(position).forEach(key => {
                watermark.style[key] = position[key];
            });

            // Add some randomness to make it harder to predict
            const randomOffset = Math.random() * 20 - 10;
            watermark.style.marginLeft = `${randomOffset}px`;
            watermark.style.marginTop = `${randomOffset}px`;
        });
    }

    startPositionRotation() {
        setInterval(() => {
            this.currentPositionIndex = (this.currentPositionIndex + 1) % this.positions.length;
            this.updateWatermarkPositions();
        }, 3000); // Change position every 3 seconds
    }

    startTimestampUpdate() {
        setInterval(() => {
            this.studentInfo.timestamp = new Date().toLocaleString();
            this.updateWatermarkContent();
        }, 30000); // Update timestamp every 30 seconds
    }

    addCanvasWatermark(canvas, ctx) {
        const canvasWidth = canvas.width;
        const canvasHeight = canvas.height;
        
        // Save current context
        ctx.save();
        
        // Set watermark style
        ctx.globalAlpha = 0.1;
        ctx.fillStyle = '#808080';
        ctx.font = '14px monospace';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        
        // Add multiple watermarks across the canvas
        const watermarkText = `${this.studentInfo.name} | ${this.studentInfo.rollNo} | ${this.studentInfo.ipAddress}`;
        
        for (let x = 100; x < canvasWidth; x += 200) {
            for (let y = 100; y < canvasHeight; y += 150) {
                ctx.save();
                ctx.translate(x, y);
                ctx.rotate(-Math.PI / 12); // -15 degrees
                ctx.fillText(watermarkText, 0, 0);
                ctx.restore();
            }
        }
        
        // Restore context
        ctx.restore();
    }

    updateStudentInfo(info) {
        this.studentInfo = { ...this.studentInfo, ...info };
        this.updateWatermarkContent();
    }

    hideWatermarks() {
        this.watermarks.forEach(watermark => {
            watermark.style.display = 'none';
        });
    }

    showWatermarks() {
        this.watermarks.forEach(watermark => {
            watermark.style.display = 'block';
        });
    }
}

// Initialize watermark manager
document.addEventListener('DOMContentLoaded', () => {
    window.watermarkManager = new WatermarkManager();
});