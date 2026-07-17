document.addEventListener('DOMContentLoaded', () => {

    const loginForm = document.getElementById('loginForm');
    const registerForm = document.getElementById('registerForm');

    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;
            const spinner = document.getElementById('loginSpinner');
            const btn = document.getElementById('loginBtn');
            
            try {
                spinner.classList.remove('d-none');
                btn.disabled = true;
                
                const data = await apiCall('/auth/login', 'POST', { username, password });
                
                localStorage.setItem('token', data.token);
                localStorage.setItem('user', JSON.stringify(data));
                
                window.location.href = '/dashboard.html';
            } catch (error) {
                showAlert(error.message, 'danger');
                spinner.classList.add('d-none');
                btn.disabled = false;
            }
        });
    }

    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            
            if (password !== confirmPassword) {
                showAlert("Passwords do not match!", 'danger');
                return;
            }
            
            const payload = {
                firstName: document.getElementById('firstName').value,
                lastName: document.getElementById('lastName').value,
                username: document.getElementById('username').value,
                email: document.getElementById('email').value,
                password: password,
                currency: 'USD'
            };
            
            const spinner = document.getElementById('registerSpinner');
            const btn = document.getElementById('registerBtn');
            
            try {
                spinner.classList.remove('d-none');
                btn.disabled = true;
                
                await apiCall('/auth/register', 'POST', payload);
                
                showAlert("Registration successful! Redirecting to login...", 'success');
                setTimeout(() => window.location.href = '/login.html', 1500);
                
            } catch (error) {
                let msg = error.message;
                // If validation errors
                if (typeof error === 'object' && !error.message && Object.keys(error).length > 0) {
                    msg = Object.values(error).join('<br>');
                }
                showAlert(msg || 'Something went wrong', 'danger');
                spinner.classList.add('d-none');
                btn.disabled = false;
            }
        });
    }
});
