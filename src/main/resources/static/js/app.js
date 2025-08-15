const API_BASE_URL = 'http://localhost:8000';

function showMessage(elementId, message, isError = true) {
    const messageElement = document.getElementById(elementId);
    if (!messageElement) return;
    messageElement.textContent = message;
    messageElement.classList.toggle('text-red-500', isError);
    messageElement.classList.toggle('text-green-500', !isError);
    messageElement.classList.remove('hidden');
}

function checkAuth() {
    const token = localStorage.getItem('token');
    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.classList.toggle('hidden', !token);
    }
}

function logout() {
    localStorage.removeItem('token');
    window.location.href = '/login.html';
}

document.addEventListener('DOMContentLoaded', () => {
    checkAuth();

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', logout);
    }

    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const userData = {
                email: document.getElementById('email').value,
                password: document.getElementById('password').value,
                dob: document.getElementById('dob').value,
                profession: document.getElementById('profession').value,
                mobile_number: document.getElementById('mobile_number').value
            };
            try {
                const response = await fetch(`${API_BASE_URL}/api/url/register`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(userData)
                });
                if (response.ok) {
                    showMessage('registerMessage', 'Registration successful! Please login.', false);
                    setTimeout(() => window.location.href = '/login.html', 2000);
                } else {
                    const error = await response.json();
                    showMessage('registerMessage', error.message || error.error || 'Registration failed');

                }
            } catch {
                showMessage('registerMessage', 'Error connecting to server');
            }
        });
    }

    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const credentials = {
                email: document.getElementById('email').value,
                password: document.getElementById('password').value
            };
            try {
                const response = await fetch(`${API_BASE_URL}/api/url/login`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(credentials)
                });
                if (response.ok) {
                    const data = await response.json();
                    localStorage.setItem('token', data.token);
                    showMessage('loginMessage', 'Login successful!', false);
                    setTimeout(() => window.location.href = '/urls.html', 2000);
                } else {
                    const error = await response.json();
                    showMessage('loginMessage', error.message || error.error || 'Login failed');

                }
            } catch {
                showMessage('loginMessage', 'Error connecting to server');
            }
        });
    }

    const urlForm = document.getElementById('urlForm');
    if (urlForm) {
        urlForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const urlData = {
                urlName: document.getElementById('urlName').value,
                urlCategory: document.getElementById('urlCategory').value,
                urlDescription: document.getElementById('urlDescription').value,
                urlLink: document.getElementById('urlLink').value
            };
            try {
                const response = await fetch(`${API_BASE_URL}/apis/url/insert`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'token': localStorage.getItem('token')
                    },
                    body: JSON.stringify(urlData)
                });
                if (response.ok) {
                    showMessage('urlMessage', 'URL added successfully!', false);
                    urlForm.reset();
                    loadUrls();
                } else {
                const error = await response.json();
                                showMessage('urlMessage', error.message || error.error || 'Failed to add URL');

                }
            } catch {
                showMessage('urlMessage', 'Error connecting to server');
            }
        });
    }

    async function loadUrls() {
        const urlList = document.getElementById('urlList');
        if (!urlList) return;

        try {
            const response = await fetch(`${API_BASE_URL}/apis/url/get-url`, {
                headers: { 'token': localStorage.getItem('token') }
            });

            if (response.ok) {
                const data = await response.json();
                urlList.innerHTML = '';

                data.urls_list.forEach(url => {
                    const urlDiv = document.createElement('div');
                    urlDiv.className = 'bg-white p-4 rounded-lg shadow-md';
                    urlDiv.innerHTML = `
                        <p><strong>Name:</strong> ${url.urlName}</p>
                        <p><strong>Category:</strong> ${url.urlCategory}</p>
                        <p><strong>Description:</strong> ${url.urlDescription}</p>
                        <p><strong>Link:</strong> <a href="${url.urlLink}" target="_blank" class="text-blue-600 underline">${url.urlLink}</a></p>
                        <button class="deleteUrlBtn bg-red-600 text-white p-2 mt-2 rounded" data-url-id="${url.url_id}">Delete</button>
                        <button class="editUrlBtn bg-yellow-500 text-white p-2 mt-2 ml-2 rounded" data-url='${JSON.stringify(url)}'>Edit</button>
                    `;

                    urlList.appendChild(urlDiv);
                });

                document.querySelectorAll('.deleteUrlBtn').forEach(btn => {
                    btn.addEventListener('click', async () => {
                        const urlId = btn.getAttribute('data-url-id');
                        try {
                            const response = await fetch(`${API_BASE_URL}/apis/url/delete-url?url_id=${urlId}`, {
                                method: 'DELETE',
                                headers: { 'token': localStorage.getItem('token') }
                            });
                            if (response.ok) {
                                showMessage('urlMessage', 'URL deleted successfully!', false);
                                loadUrls();
                            } else {
                                showMessage('urlMessage', 'Failed to delete URL');
                            }
                        } catch {
                            showMessage('urlMessage', 'Error connecting to server');
                        }
                    });
                });

                document.querySelectorAll('.editUrlBtn').forEach(btn => {
                    btn.addEventListener('click', () => {
                        const url = JSON.parse(btn.getAttribute('data-url'));
                        const existingForm = btn.parentElement.querySelector('.inlineEditForm');
                            if (existingForm) {
                                existingForm.remove();
                            }
                        const formDiv = document.createElement('div');
                        formDiv.innerHTML = `
                            <form class="inlineEditForm mt-4 bg-gray-100 p-4 rounded">
                                <input class="editName w-full mb-2 p-2 border" placeholder="${url.urlName}" />
                                <input class="editCategory w-full mb-2 p-2 border" placeholder="${url.urlCategory}" />
                                <input class="editDescription w-full mb-2 p-2 border" placeholder="${url.urlDescription}" />
                                <input class="editLink w-full mb-2 p-2 border" placeholder="${url.urlLink}" />
                                <button type="submit" class="bg-blue-600 text-white p-2 rounded">Update</button>
                            </form>
                        `;
                        btn.parentElement.appendChild(formDiv);

                        formDiv.querySelector('.inlineEditForm').addEventListener('submit', async (e) => {
                            e.preventDefault();
                            const updatedUrl = {
                                urlId: url.url_id,
                                urlName: formDiv.querySelector('.editName').value || url.urlName,
                                urlCategory: formDiv.querySelector('.editCategory').value || url.urlCategory,
                                urlDescription: formDiv.querySelector('.editDescription').value || url.urlDescription,
                                urlLink: formDiv.querySelector('.editLink').value || url.urlLink
                            };

                            try {
                                const response = await fetch(`${API_BASE_URL}/apis/url/update-url?url_id=${updatedUrl.urlId}`, {
                                                           method: 'PUT',
                                                           headers: {
                                                               'Content-Type': 'application/json',
                                                               'token': localStorage.getItem('token')
                                                           },
                                                           body: JSON.stringify(updatedUrl)
                                                       });
                                if (response.ok) {
                                    showMessage('urlMessage', 'URL updated successfully!', false);
                                    loadUrls();
                                } else {

                                    const error = await response.json();
                                    showMessage('urlMessage', error.message || error.error || 'Failed to add URL');
                                }
                            } catch {
                                showMessage('urlMessage', 'Error connecting to server');
                            }
                        });
                    });
                });
            }
        } catch {
            showMessage('urlMessage', 'Error loading URLs');
        }
    }

    async function loadProfile() {
        const profileDetails = document.getElementById('profileDetails');
        if (!profileDetails) return;

        try {
            const response = await fetch(`${API_BASE_URL}/api/url/retrieve-user`, {
                headers: { 'token': localStorage.getItem('token') }
            });
            if (response.ok) {
                const user = await response.json();
                profileDetails.innerHTML = `
                    <p><strong>User ID:</strong> ${user.userId}</p>
                    <p><strong>Email:</strong> ${user.email}</p>
                    <p><strong>DOB:</strong> ${user.dob}</p>
                    <p><strong>Profession:</strong> ${user.profession}</p>
                    <p><strong>Mobile:</strong> ${user.mobile_number}</p>
                `;
            } else {
                showMessage('profileMessage', 'Failed to load profile');
            }
        } catch {
            showMessage('profileMessage', 'Error connecting to server');
        }
    }

    const deleteAccountBtn = document.getElementById('deleteAccountBtn');
    if (deleteAccountBtn) {
        deleteAccountBtn.addEventListener('click', async () => {
            if (confirm('Are you sure you want to delete your account?')) {
                try {
                    const response = await fetch(`${API_BASE_URL}/api/url/delete`, {
                        method: 'DELETE',
                        headers: { 'token': localStorage.getItem('token') }
                    });
                    if (response.ok) {
                        localStorage.removeItem('token');
                        showMessage('profileMessage', 'Account deleted', false);
                        setTimeout(() => window.location.href = '/login.html', 2000);
                    } else {
                        showMessage('profileMessage', 'Failed to delete account');
                    }
                } catch {
                    showMessage('profileMessage', 'Error connecting to server');
                }
            }
        });
    }
    //update user details
   document.addEventListener('click', async (e) => {
       if (e.target && e.target.id === 'editProfileBtn') {
           const formContainer = document.getElementById('editProfileFormContainer');

           // If a form already exists, remove it and return (toggle behavior)
           const existingForm = formContainer.querySelector('.inlineEditForm');
           if (existingForm) {
               existingForm.remove();
               return;
           }

           try {
               const response = await fetch(`${API_BASE_URL}/api/url/retrieve-user`, {
                   headers: { 'token': localStorage.getItem('token') }
               });
               if (!response.ok) throw new Error();
               const user = await response.json();

               // Create the form
               const formDiv = document.createElement('div');
               formDiv.innerHTML = `
                   <form class="inlineEditForm mt-4 bg-gray-100 p-4 rounded">
                       <input type="email" id="editEmail" class="w-full p-2 mb-2 border" value="${user.email}" required />
                       <input type="date" id="editDob" class="w-full p-2 mb-2 border" value="${user.dob}" required />
                       <input type="text" id="editProfession" class="w-full p-2 mb-2 border" value="${user.profession}" required />
                       <input type="text" id="editMobile" class="w-full p-2 mb-2 border" value="${user.mobile_number}" required />
                       <button type="submit" class="bg-blue-600 text-white p-2 rounded">Update</button>
                   </form>
               `;

               formContainer.innerHTML = ''; // Clear anything before adding new
               formContainer.appendChild(formDiv);

               // Add form submission listener
               formDiv.querySelector('.inlineEditForm').addEventListener('submit', async (event) => {
                   event.preventDefault();

                   const updatedUser = {
                       email: document.getElementById('editEmail').value,
                       dob: document.getElementById('editDob').value,
                       profession: document.getElementById('editProfession').value,
                       mobile_number: document.getElementById('editMobile').value
                   };

                   try {
                       const updateResponse = await fetch(`${API_BASE_URL}/api/url/update-user`, {
                           method: 'PUT',
                           headers: {
                               'Content-Type': 'application/json',
                               'token': localStorage.getItem('token')
                           },
                           body: JSON.stringify(updatedUser)
                       });

                       if (updateResponse.ok) {
                           showMessage('profileMessage', 'Profile updated successfully!', false);
                           loadProfile();

                           // Remove the form after successful update
                           formDiv.remove();
                       } else {
                           const error = await updateResponse.json();
                           showMessage('profileMessage', error.message || 'Failed to update profile');
                       }
                   } catch {
                       showMessage('profileMessage', 'Error connecting to server');
                   }
               });

           } catch {
               showMessage('profileMessage', 'Error loading user data');
           }
       }
   });



    const pathname = window.location.pathname;

    if (pathname.endsWith('/urls.html')) {
        loadUrls();
        loadProfile();
    }

    if (pathname.endsWith('/profile.html')) {
        loadProfile();
    }

});