// Modern Banking Dashboard Background Animation
class BankingBackground {
    constructor() {
        this.container = document.querySelector('.banking-background');
        this.init();
    }

    init() {
        this.createCoins();
        this.createConnectionLines();
        this.createParticles();
        this.createCurrencySymbols();
        this.animateElements();
    }

    createCoins() {
        const coinsContainer = document.createElement('div');
        coinsContainer.className = 'coins-container';
        
        for (let i = 0; i < 15; i++) {
            const coin = document.createElement('div');
            coin.className = 'coin';
            coin.style.left = `${Math.random() * 100}%`;
            coin.style.animationDelay = `${Math.random() * 20}s`;
            coin.style.animationDuration = `${15 + Math.random() * 10}s`;
            coinsContainer.appendChild(coin);
        }
        
        this.container.appendChild(coinsContainer);
    }

    createConnectionLines() {
        const linesContainer = document.createElement('div');
        linesContainer.className = 'connection-lines';
        
        // Horizontal lines
        for (let i = 0; i < 8; i++) {
            const line = document.createElement('div');
            line.className = 'connection-line';
            line.style.top = `${15 + i * 10}%`;
            line.style.animationDelay = `${i * 1.5}s`;
            linesContainer.appendChild(line);
        }
        
        // Vertical lines
        for (let i = 0; i < 6; i++) {
            const line = document.createElement('div');
            line.className = 'connection-line';
            line.style.left = `${10 + i * 15}%`;
            line.style.width = '2px';
            line.style.height = '100%';
            line.style.animationDelay = `${i * 2}s`;
            linesContainer.appendChild(line);
        }
        
        this.container.appendChild(linesContainer);
    }

    createParticles() {
        const particlesContainer = document.createElement('div');
        particlesContainer.className = 'particles-container';
        
        for (let i = 0; i < 30; i++) {
            const particle = document.createElement('div');
            particle.className = 'particle';
            particle.style.left = `${Math.random() * 100}%`;
            particle.style.animationDelay = `${Math.random() * 15}s`;
            particle.style.animationDuration = `${10 + Math.random() * 10}s`;
            particlesContainer.appendChild(particle);
        }
        
        this.container.appendChild(particlesContainer);
    }

    createCurrencySymbols() {
        const symbolsContainer = document.createElement('div');
        symbolsContainer.className = 'currency-symbols';
        
        const symbols = ['$', '€', '£', '¥', '₹', '₿'];
        
        for (let i = 0; i < 20; i++) {
            const symbol = document.createElement('div');
            symbol.className = 'currency-symbol';
            symbol.textContent = symbols[Math.floor(Math.random() * symbols.length)];
            symbol.style.left = `${Math.random() * 100}%`;
            symbol.style.animationDelay = `${Math.random() * 25}s`;
            symbol.style.animationDuration = `${20 + Math.random() * 10}s`;
            symbolsContainer.appendChild(symbol);
        }
        
        this.container.appendChild(symbolsContainer);
    }

    animateElements() {
        // Add subtle mouse movement parallax effect
        document.addEventListener('mousemove', (e) => {
            const x = (e.clientX / window.innerWidth) * 20 - 10;
            const y = (e.clientY / window.innerHeight) * 20 - 10;
            
            this.container.style.transform = `translate(${x * 0.5}px, ${y * 0.5}px)`;
        });

        // Add resize handler
        window.addEventListener('resize', () => {
            this.container.style.transform = 'translate(0, 0)';
        });
    }
}

// Initialize the banking background when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    new BankingBackground();
});

// Add interactive hover effects for dashboard elements
document.addEventListener('DOMContentLoaded', () => {
    // Add glow effect to interactive elements
    const interactiveElements = document.querySelectorAll('button, .check-balance-btn');
    
    interactiveElements.forEach(element => {
        element.addEventListener('mouseenter', function() {
            this.style.boxShadow = '0 0 20px rgba(59, 130, 246, 0.6)';
            this.style.transform = 'scale(1.05)';
        });
        
        element.addEventListener('mouseleave', function() {
            this.style.boxShadow = '';
            this.style.transform = 'scale(1)';
        });
    });
});