// Ganesh Bank - Dashboard JavaScript

// Global state
let currentBalance = 0;
let hasAccount = false;
let pinVerified = false;
const USER_PIN = '1234'; // Default PIN - in production, this should be stored securely

// Initialize dashboard
document.addEventListener('DOMContentLoaded', function() {
    checkAccountStatus();
});

// Check if user has account (don't load balance automatically)
async function checkAccountStatus() {
    try {
        const response = await fetch('/api/account/exists');
        const data = await response.json();
        hasAccount = data.hasAccount;
        
        // Don't auto-load balance - user must click "Check Balance"
        if (hasAccount) {
            // Only show the balance card structure (hidden by default)
            const balanceCard = document.getElementById('balanceCard');
            if (balanceCard) {
                balanceCard.classList.remove('hidden');
            }
        }
    } catch (error) {
        console.error('Error checking account status:', error);
    }
}

// Check Balance
async function checkBalance() {
    try {
        const response = await fetch('/api/account/balance');
        const data = await response.json();
        
        if (data.success) {
            currentBalance = parseFloat(data.balance);
            
            // Show balance card if hidden
            const balanceCard = document.getElementById('balanceCard');
            if (balanceCard && balanceCard.classList.contains('hidden')) {
                balanceCard.classList.remove('hidden');
            }
            
            updateBalanceDisplay(data.accountNumber, currentBalance);
            showToast(`Balance: $${formatCurrency(currentBalance)}`, 'success');
        } else {
            showToast(data.message || 'Failed to load balance', 'error');
        }
    } catch (error) {
        showToast('Error loading balance', 'error');
        console.error('Balance error:', error);
    }
}

// Update balance display
function updateBalanceDisplay(accountNumber, balance) {
    const accountNumberEl = document.getElementById('accountNumber');
    const balanceValueEl = document.getElementById('balanceValue');
    
    if (accountNumberEl) {
        accountNumberEl.textContent = accountNumber;
    }
    
    if (balanceValueEl) {
        // Animate the balance
        animateValue(balanceValueEl, 0, balance, 1000);
    }
}

// Animate number value
function animateValue(element, start, end, duration) {
    const startTime = performance.now();
    
    function update(currentTime) {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);
        
        // Easing function
        const easeOutQuart = 1 - Math.pow(1 - progress, 4);
        const current = start + (end - start) * easeOutQuart;
        
        element.textContent = formatCurrency(current);
        
        if (progress < 1) {
            requestAnimationFrame(update);
        }
    }
    
    requestAnimationFrame(update);
}

// Format currency
function formatCurrency(value) {
    return parseFloat(value).toLocaleString('en-US', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

// Open Saving Account
async function openAccount() {
    try {
        const response = await fetch('/api/account/open', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        const data = await response.json();
        
        if (data.success) {
            showToast('Saving Account Opened Successfully!', 'success');
            
            // Reload page to update UI
            setTimeout(() => {
                window.location.reload();
            }, 1500);
        } else {
            showToast(data.message || 'Failed to open account', 'error');
        }
    } catch (error) {
        showToast('Error opening account', 'error');
        console.error('Open account error:', error);
    }
}

// Show Deposit Modal
function showDepositModal() {
    document.getElementById('depositModal').classList.add('active');
    document.getElementById('depositAmount').value = '';
    document.getElementById('depositError').textContent = '';
    document.getElementById('depositAmount').focus();
}

// Close Deposit Modal
function closeDepositModal() {
    document.getElementById('depositModal').classList.remove('active');
}

// Deposit Money
async function depositMoney() {
    const amount = parseFloat(document.getElementById('depositAmount').value);
    const errorEl = document.getElementById('depositError');
    
    if (!amount || amount <= 0) {
        errorEl.textContent = 'Please enter a valid amount';
        return;
    }
    
    try {
        const response = await fetch('/api/transaction/deposit', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ amount: amount })
        });
        
        const data = await response.json();
        
        if (data.success) {
            closeDepositModal();
            currentBalance = parseFloat(data.balance);
            updateBalanceDisplay(data.accountNumber, currentBalance);
            showToast(`Deposited $${formatCurrency(amount)} successfully!`, 'success');
            
            // Trigger confetti animation
            triggerConfetti();
        } else {
            errorEl.textContent = data.message || 'Deposit failed';
        }
    } catch (error) {
        errorEl.textContent = 'Error processing deposit';
        console.error('Deposit error:', error);
    }
}

// Show Withdraw Modal
function showWithdrawModal() {
    document.getElementById('withdrawModal').classList.add('active');
    document.getElementById('withdrawAmount').value = '';
    document.getElementById('withdrawError').textContent = '';
    document.getElementById('withdrawAmount').focus();
}

// Close Withdraw Modal
function closeWithdrawModal() {
    document.getElementById('withdrawModal').classList.remove('active');
}

// Withdraw Money
async function withdrawMoney() {
    const amount = parseFloat(document.getElementById('withdrawAmount').value);
    const errorEl = document.getElementById('withdrawError');
    
    if (!amount || amount <= 0) {
        errorEl.textContent = 'Please enter a valid amount';
        return;
    }
    
    if (amount > currentBalance) {
        errorEl.textContent = 'Insufficient balance';
        return;
    }
    
    try {
        const response = await fetch('/api/transaction/withdraw', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ amount: amount })
        });
        
        const data = await response.json();
        
        if (data.success) {
            closeWithdrawModal();
            currentBalance = parseFloat(data.balance);
            updateBalanceDisplay(data.accountNumber, currentBalance);
            showToast(`Withdrawn $${formatCurrency(amount)} successfully!`, 'success');
        } else {
            errorEl.textContent = data.message || 'Withdrawal failed';
        }
    } catch (error) {
        errorEl.textContent = 'Error processing withdrawal';
        console.error('Withdraw error:', error);
    }
}

// View Transactions
async function viewTransactions() {
    try {
        const response = await fetch('/api/transaction/history');
        const transactions = await response.json();
        
        const tbody = document.getElementById('transactionsTableBody');
        const noTransactions = document.getElementById('noTransactions');
        const section = document.getElementById('transactionsSection');
        
        tbody.innerHTML = '';
        
        if (transactions.length === 0) {
            noTransactions.classList.remove('hidden');
        } else {
            noTransactions.classList.add('hidden');
            
            transactions.forEach(tx => {
                const row = document.createElement('tr');
                const date = new Date(tx.transactionDate).toLocaleString();
                const typeClass = tx.type === 'DEPOSIT' ? 'deposit' : 'withdraw';
                const typeLabel = tx.type === 'DEPOSIT' ? 'Deposit' : 'Withdraw';
                
                row.innerHTML = `
                    <td>${date}</td>
                    <td><span class="transaction-type ${typeClass}">${typeLabel}</span></td>
                    <td>$${formatCurrency(tx.amount)}</td>
                    <td>$${formatCurrency(tx.balanceAfter)}</td>
                `;
                tbody.appendChild(row);
            });
        }
        
        section.classList.remove('hidden');
        section.scrollIntoView({ behavior: 'smooth' });
    } catch (error) {
        showToast('Error loading transactions', 'error');
        console.error('Transactions error:', error);
    }
}

// Hide Transactions
function hideTransactions() {
    document.getElementById('transactionsSection').classList.add('hidden');
}

// Show Transfer Modal
function showTransferModal() {
    document.getElementById('transferModal').classList.add('active');
    document.getElementById('toAccountNumber').value = '';
    document.getElementById('transferAmount').value = '';
    document.getElementById('transferDescription').value = '';
    document.getElementById('transferError').textContent = '';
    document.getElementById('toAccountNumber').focus();
}

// Close Transfer Modal
function closeTransferModal() {
    document.getElementById('transferModal').classList.remove('active');
}

// Transfer Money
async function transferMoney() {
    const toAccountNumber = document.getElementById('toAccountNumber').value.trim();
    const amount = parseFloat(document.getElementById('transferAmount').value);
    const description = document.getElementById('transferDescription').value.trim();
    const errorEl = document.getElementById('transferError');
    
    if (!toAccountNumber) {
        errorEl.textContent = 'Please enter recipient account number';
        return;
    }
    
    if (!amount || amount <= 0) {
        errorEl.textContent = 'Please enter a valid amount';
        return;
    }
    
    if (amount > currentBalance) {
        errorEl.textContent = 'Insufficient balance';
        return;
    }
    
    try {
        const response = await fetch('/api/transaction/transfer', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ 
                toAccountNumber: toAccountNumber, 
                amount: amount,
                description: description 
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            closeTransferModal();
            currentBalance = parseFloat(data.remainingBalance);
            updateBalanceDisplay(data.fromAccountNumber, currentBalance);
            showToast(`Transferred $${formatCurrency(amount)} to ${toAccountNumber} successfully!`, 'success');
            
            // Trigger confetti animation
            triggerConfetti();
        } else {
            errorEl.textContent = data.message || 'Transfer failed';
        }
    } catch (error) {
        errorEl.textContent = 'Error processing transfer';
        console.error('Transfer error:', error);
    }
}

// Download Statement
async function downloadStatement() {
    try {
        const response = await fetch('/api/transaction/statement/download');
        
        if (response.ok) {
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `Ganesh_Bank_Statement_${new Date().toISOString().split('T')[0]}.csv`;
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            window.URL.revokeObjectURL(url);
            
            showToast('Statement downloaded successfully!', 'success');
        } else {
            showToast('Failed to download statement', 'error');
        }
    } catch (error) {
        showToast('Error downloading statement', 'error');
        console.error('Download error:', error);
    }
}

// Logout
async function logout() {
    try {
        await fetch('/api/auth/logout', {
            method: 'POST'
        });
        
        localStorage.removeItem('jwt_token');
        localStorage.removeItem('username');
        
        window.location.href = '/login';
    } catch (error) {
        console.error('Logout error:', error);
        window.location.href = '/login';
    }
}

// Show Toast Notification
function showToast(message, type = 'success') {
    const toast = document.getElementById('toast');
    const toastMessage = document.getElementById('toastMessage');
    
    toast.className = 'toast ' + type;
    toastMessage.textContent = message;
    
    setTimeout(() => {
        toast.classList.add('show');
    }, 10);
    
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// Confetti Animation
function triggerConfetti() {
    const canvas = document.getElementById('confetti-canvas');
    const ctx = canvas.getContext('2d');
    
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;
    
    const particles = [];
    const colors = ['#667eea', '#764ba2', '#48bb78', '#ed8936', '#f56565', '#38b2ac'];
    
    // Create particles
    for (let i = 0; i < 150; i++) {
        particles.push({
            x: canvas.width / 2,
            y: canvas.height / 2,
            vx: (Math.random() - 0.5) * 20,
            vy: (Math.random() - 0.5) * 20 - 5,
            color: colors[Math.floor(Math.random() * colors.length)],
            size: Math.random() * 8 + 4,
            rotation: Math.random() * 360,
            rotationSpeed: (Math.random() - 0.5) * 10
        });
    }
    
    let animationId;
    
    function animate() {
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        
        let activeParticles = 0;
        
        particles.forEach(p => {
            p.x += p.vx;
            p.y += p.vy;
            p.vy += 0.3; // Gravity
            p.rotation += p.rotationSpeed;
            
            if (p.y < canvas.height) {
                activeParticles++;
                ctx.save();
                ctx.translate(p.x, p.y);
                ctx.rotate((p.rotation * Math.PI) / 180);
                ctx.fillStyle = p.color;
                ctx.fillRect(-p.size / 2, -p.size / 2, p.size, p.size);
                ctx.restore();
            }
        });
        
        if (activeParticles > 0) {
            animationId = requestAnimationFrame(animate);
        } else {
            ctx.clearRect(0, 0, canvas.width, canvas.height);
        }
    }
    
    animate();
    
    // Stop after 3 seconds
    setTimeout(() => {
        cancelAnimationFrame(animationId);
        ctx.clearRect(0, 0, canvas.width, canvas.height);
    }, 3000);
}

// Handle window resize for confetti
window.addEventListener('resize', () => {
    const canvas = document.getElementById('confetti-canvas');
    if (canvas) {
        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;
    }
});

// Close modals on outside click
window.addEventListener('click', (e) => {
    const depositModal = document.getElementById('depositModal');
    const withdrawModal = document.getElementById('withdrawModal');
    const transferModal = document.getElementById('transferModal');
    
    if (e.target === depositModal) {
        closeDepositModal();
    }
    if (e.target === withdrawModal) {
        closeWithdrawModal();
    }
    if (e.target === transferModal) {
        closeTransferModal();
    }
});

// Handle Enter key in modals
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
        closeDepositModal();
        closeWithdrawModal();
        closeTransferModal();
        closePinModal();
        closeScannerModal();
    }
});

// ==================== PIN MODAL FUNCTIONS ====================

// Show PIN Modal
function showPinModal() {
    document.getElementById('pinModal').classList.add('active');
    document.getElementById('pinInput').value = '';
    document.getElementById('pinError').textContent = '';
    document.getElementById('pinInput').focus();
}

// Close PIN Modal
function closePinModal() {
    document.getElementById('pinModal').classList.remove('active');
}

// Verify PIN and Show Balance
async function verifyPinAndShowBalance() {
    const pinInput = document.getElementById('pinInput').value;
    const errorEl = document.getElementById('pinError');
    
    if (!pinInput || pinInput.length !== 4) {
        errorEl.textContent = 'Please enter a 4-digit PIN';
        return;
    }
    
    if (pinInput === USER_PIN) {
        pinVerified = true;
        closePinModal();
        await checkBalance();
        showToast('PIN verified successfully!', 'success');
    } else {
        errorEl.textContent = 'Incorrect PIN. Please try again.';
        document.getElementById('pinInput').value = '';
    }
}

// ==================== ACCOUNT SCANNER FUNCTIONS ====================

// Show Account Scanner Modal
function showAccountScanner() {
    document.getElementById('scannerModal').classList.add('active');
    document.getElementById('scannerAccountInput').value = '';
    document.getElementById('scannerError').textContent = '';
    document.getElementById('scannerResult').classList.add('hidden');
    startScannerAnimation();
}

// Close Scanner Modal
function closeScannerModal() {
    document.getElementById('scannerModal').classList.remove('active');
    stopScannerAnimation();
}

// Start Scanner Animation
let scannerInterval;
function startScannerAnimation() {
    const scannerLine = document.querySelector('.scanner-line');
    if (scannerLine) {
        scannerLine.style.animation = 'scan 2s linear infinite';
    }
    
    // Simulate scanning for 3 seconds
    scannerInterval = setTimeout(() => {
        showToast('No account detected nearby. Try manual search.', 'info');
    }, 3000);
}

// Stop Scanner Animation
function stopScannerAnimation() {
    if (scannerInterval) {
        clearTimeout(scannerInterval);
    }
}

// Search Account
async function searchAccount() {
    const accountNumber = document.getElementById('scannerAccountInput').value.trim();
    const errorEl = document.getElementById('scannerError');
    const resultDiv = document.getElementById('scannerResult');
    
    if (!accountNumber) {
        errorEl.textContent = 'Please enter an account number';
        resultDiv.classList.add('hidden');
        return;
    }
    
    // Show loading
    errorEl.textContent = '';
    resultDiv.classList.add('hidden');
    
    try {
        // Call API to search for account
        const response = await fetch(`/api/account/search?accountNumber=${encodeURIComponent(accountNumber)}`);
        const data = await response.json();
        
        if (data.success && data.found) {
            document.getElementById('foundAccountNumber').textContent = data.accountNumber;
            document.getElementById('foundAccountHolder').textContent = data.accountHolder;
            resultDiv.classList.remove('hidden');
            showToast('Account found!', 'success');
        } else {
            errorEl.textContent = 'Account not found. Please check the account number.';
            resultDiv.classList.add('hidden');
        }
    } catch (error) {
        // For demo, simulate finding an account
        simulateAccountSearch(accountNumber);
    }
}

// Simulate Account Search (for demo purposes)
function simulateAccountSearch(accountNumber) {
    const errorEl = document.getElementById('scannerError');
    const resultDiv = document.getElementById('scannerResult');
    
    // Simulate API delay
    setTimeout(() => {
        if (accountNumber.toUpperCase().startsWith('KB') && accountNumber.length >= 10) {
            document.getElementById('foundAccountNumber').textContent = accountNumber.toUpperCase();
            document.getElementById('foundAccountHolder').textContent = 'Demo User';
            resultDiv.classList.remove('hidden');
            showToast('Account found!', 'success');
        } else {
            errorEl.textContent = 'Account not found. Please check the account number.';
            resultDiv.classList.add('hidden');
        }
    }, 1000);
}

// Handle Enter key in PIN input
document.addEventListener('DOMContentLoaded', function() {
    const pinInput = document.getElementById('pinInput');
    if (pinInput) {
        pinInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                verifyPinAndShowBalance();
            }
        });
    }
    
    const scannerInput = document.getElementById('scannerAccountInput');
    if (scannerInput) {
        scannerInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                searchAccount();
            }
        });
    }
});
