import { createRouter, createWebHistory } from 'vue-router';
import Home from '../pages/Home.vue';
import Login from '../pages/Login.vue';
import Feed from '../pages/Feed.vue';
import Social from "../pages/Social.vue";


const routes = [
    { path: '/', name: 'Home', component: Home },
    { path: '/login', name: 'Login', component: Login },
    { path: '/feed', name: 'Feed', component: Feed }, // New feed route
    //{ path: '/albums', name: 'Albums', component: Albums },
    //{ path: '/collections', name: 'Collections', component: Collections },
    { path: '/social', name: 'Social', component: Social },
    //{ path: '/profile', name: 'Profile', component: Profile },
];

const router = createRouter({
    history: createWebHistory(),
    routes,
});

// Navigation guard to protect routes
router.beforeEach((to, from, next) => {
    const isAuthenticated = !!localStorage.getItem('token');

    // Prevent logged-in users from accessing the login page
    if (to.name === 'Login' && isAuthenticated) {
        next({ name: 'Feed' });
    } else {
        next();
    }
});


export default router;
