class ColorGuessGame {
    constructor() {
        this.score = 0;
        this.attempts = 0;
        this.streak = 0;
        this.difficulty = 'easy';
        this.currentColor = null;
        this.gameActive = false;
        this.roundActive = false;

        this.init();
        this.setupEventListeners();
    }

    init() {
        this.generateNewRound();
    }

    setupEventListeners() {
        document.getElementById('nextBtn').addEventListener('click', () => {
            this.generateNewRound();
        });

        document.getElementById('resetBtn').addEventListener('click', () => {
            this.resetGame();
        });

        document.querySelectorAll('.difficulty-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                document.querySelectorAll('.difficulty-btn').forEach(b => b.classList.remove('active'));
                e.target.classList.add('active');
                this.difficulty = e.target.dataset.difficulty;
                this.resetGame();
            });
        });
    }

    generateColor() {
        const range = this.getDifficultyRange();
        return {
            r: Math.floor(Math.random() * range),
            g: Math.floor(Math.random() * range),
            b: Math.floor(Math.random() * range)
        };
    }

    getDifficultyRange() {
        switch (this.difficulty) {
            case 'easy':
                return 101; // 0-100
            case 'medium':
                return 151; // 0-150
            case 'hard':
                return 256; // 0-255
            default:
                return 101;
        }
    }

    generateOptions() {
        const options = [this.currentColor];

        // Generate random options
        while (options.length < 4) {
            const randomColor = this.generateColor();
            // Avoid duplicates
            if (!options.some(opt => opt.r === randomColor.r && opt.g === randomColor.g && opt.b === randomColor.b)) {
                options.push(randomColor);
            }
        }

        // Shuffle options
        return options.sort(() => Math.random() - 0.5);
    }

    rgbToString(color) {
        return `rgb(${color.r}, ${color.g}, ${color.b})`;
    }

    colorToRgbText(color) {
        return `RGB(${color.r}, ${color.g}, ${color.b})`;
    }

    generateNewRound() {
        if (this.roundActive) return;

        this.roundActive = true;
        this.currentColor = this.generateColor();
        this.gameActive = true;

        // Update color display
        const colorBox = document.getElementById('colorBox');
        colorBox.style.backgroundColor = this.rgbToString(this.currentColor);

        // Show RGB text (hidden by default for better gameplay)
        document.getElementById('rgbDisplay').textContent = '?';

        // Generate options
        const options = this.generateOptions();
        this.displayOptions(options);

        // Reset feedback
        const feedback = document.getElementById('feedback');
        feedback.textContent = '';
        feedback.className = 'feedback';

        // Disable next button
        document.getElementById('nextBtn').disabled = true;
    }

    displayOptions(options) {
        const grid = document.getElementById('optionsGrid');
        grid.innerHTML = '';

        options.forEach((option, index) => {
            const btn = document.createElement('button');
            btn.className = 'option-btn';
            btn.textContent = this.colorToRgbText(option);
            btn.dataset.index = index;

            btn.addEventListener('click', () => {
                this.handleGuess(option, btn);
            });

            grid.appendChild(btn);
        });
    }

    handleGuess(guessedColor, buttonElement) {
        if (!this.gameActive) return;

        this.gameActive = false;
        this.attempts++;
        this.roundActive = false;

        const isCorrect = 
            guessedColor.r === this.currentColor.r &&
            guessedColor.g === this.currentColor.g &&
            guessedColor.b === this.currentColor.b;

        this.disableAllOptions();

        if (isCorrect) {
            this.handleCorrectGuess(buttonElement);
        } else {
            this.handleIncorrectGuess(buttonElement);
        }

        this.updateStats();
        document.getElementById('nextBtn').disabled = false;
    }

    handleCorrectGuess(buttonElement) {
        buttonElement.classList.add('correct');
        this.score += 10;
        this.streak++;

        const feedback = document.getElementById('feedback');
        feedback.textContent = `🎉 Correct! +10 points | Streak: ${this.streak}`;
        feedback.className = 'feedback correct';

        // Show RGB text
        document.getElementById('rgbDisplay').textContent = this.colorToRgbText(this.currentColor);

        // Animate score
        this.animateScore();
    }

    handleIncorrectGuess(buttonElement) {
        buttonElement.classList.add('incorrect');
        this.streak = 0;

        const feedback = document.getElementById('feedback');
        feedback.textContent = `❌ Wrong! The correct answer is: ${this.colorToRgbText(this.currentColor)}`;
        feedback.className = 'feedback incorrect';

        // Show RGB text
        document.getElementById('rgbDisplay').textContent = this.colorToRgbText(this.currentColor);

        // Highlight correct option
        this.highlightCorrectOption();
    }

    highlightCorrectOption() {
        const buttons = document.querySelectorAll('.option-btn');
        buttons.forEach(btn => {
            if (!btn.classList.contains('incorrect')) {
                const colorText = btn.textContent;
                if (colorText === this.colorToRgbText(this.currentColor)) {
                    btn.classList.add('correct');
                }
            }
        });
    }

    disableAllOptions() {
        const buttons = document.querySelectorAll('.option-btn');
        buttons.forEach(btn => btn.disabled = true);
    }

    updateStats() {
        document.getElementById('score').textContent = this.score;
        document.getElementById('attempts').textContent = this.attempts;
        document.getElementById('streak').textContent = this.streak;
    }

    animateScore() {
        const scoreElement = document.getElementById('score');
        scoreElement.style.animation = 'none';
        setTimeout(() => {
            scoreElement.style.animation = 'pulse 0.6s ease';
        }, 10);
    }

    resetGame() {
        this.score = 0;
        this.attempts = 0;
        this.streak = 0;
        this.gameActive = false;
        this.roundActive = false;

        document.getElementById('score').textContent = '0';
        document.getElementById('attempts').textContent = '0';
        document.getElementById('streak').textContent = '0';
        document.getElementById('feedback').textContent = '';

        this.generateNewRound();
    }
}

// Add pulse animation
const style = document.createElement('style');
style.textContent = `
    @keyframes pulse {
        0%, 100% {
            transform: scale(1);
        }
        50% {
            transform: scale(1.1);
        }
    }
`;
document.head.appendChild(style);

// Initialize game when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    new ColorGuessGame();
});
