class EbookReader {
    constructor(pdfUrl) {
        this.pdfDoc = null;
        this.currentPage = 1;
        this.totalPages = 0;
        this.fontSize = 16;   // affects overlays only
        this.zoomLevel = 100; // %
        this.pdfUrl = pdfUrl;

        this.canvas = document.getElementById('contentCanvas');
        this.ctx = this.canvas.getContext('2d');

        this.init();
    }

    async init() {
        try {
            this.pdfDoc = await pdfjsLib.getDocument(this.pdfUrl).promise;
            this.totalPages = this.pdfDoc.numPages;
            await this.renderCurrentPage();
            this.bindEvents();
            this.updatePageInfo();
        } catch (err) {
            console.error("Failed to load PDF:", err);
        }
    }

    async renderCurrentPage() {
        const page = await this.pdfDoc.getPage(this.currentPage);

        // ✅ Apply zoom level from slider
        const scale = this.zoomLevel / 100;
        const viewport = page.getViewport({ scale: scale });

        this.canvas.height = viewport.height;
        this.canvas.width = viewport.width;

        await page.render({
            canvasContext: this.ctx,
            viewport: viewport
        }).promise;

        // optional watermark
        if (window.watermarkManager) {
            window.watermarkManager.addCanvasWatermark(this.canvas, this.ctx);
        }
    }

    bindEvents() {
        document.getElementById('prevPage')
            .addEventListener('click', () => this.previousPage());

        document.getElementById('nextPage')
            .addEventListener('click', () => this.nextPage());

        document.getElementById('pageSlider')
            .addEventListener('input', (e) => this.goToPage(parseInt(e.target.value)));

        // ✅ Zoom slider — re-render current page
        document.getElementById('zoomSlider')
            .addEventListener('input', (e) => {
                this.zoomLevel = parseInt(e.target.value);
                document.getElementById('zoomValue').textContent = this.zoomLevel + '%';
                this.renderCurrentPage();  // 🔥 Re-render with new zoom
            });

        // ✅ Keyboard navigation
        document.addEventListener('keydown', (e) => {
            if (e.key === 'ArrowLeft' || e.key === 'PageUp') this.previousPage();
            else if (e.key === 'ArrowRight' || e.key === 'PageDown') this.nextPage();
        });
    }

    async previousPage() {
        if (this.currentPage > 1) {
            this.currentPage--;
            await this.renderCurrentPage();
            this.updatePageInfo();
        }
    }

    async nextPage() {
        if (this.currentPage < this.totalPages) {
            this.currentPage++;
            await this.renderCurrentPage();
            this.updatePageInfo();
        }
    }

    updatePageInfo() {
        document.getElementById('pageInfo').textContent =
            `Page ${this.currentPage} of ${this.totalPages}`;
        document.getElementById('pageSlider').max = this.totalPages;
        document.getElementById('pageSlider').value = this.currentPage;
    }

    async goToPage(pageNumber) {
        if (pageNumber >= 1 && pageNumber <= this.totalPages) {
            this.currentPage = pageNumber;
            await this.renderCurrentPage();
            this.updatePageInfo();
        }
    }
}

// ✅ Initialize with Thymeleaf PDF URL
document.addEventListener('DOMContentLoaded', () => {
    window.reader = new EbookReader(pdfUrl);
});
