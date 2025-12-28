import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: 'courses',
        name: 'CourseList',
        component: () => import('@/views/course/CourseList.vue')
      },
      {
        path: 'course/:id',
        name: 'CourseDetail',
        component: () => import('@/views/course/CourseDetail.vue')
      },
      {
        path: 'learn/:courseId',
        name: 'Learn',
        component: () => import('@/views/course/Learn.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'payment/:id',
        name: 'Payment',
        component: () => import('@/views/course/Payment.vue'),
        meta: { requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue')
  },
  {
    path: '/profile',
    name: 'ProfileSettings',
    component: () => import('@/views/profile/ProfileSettings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/student',
    component: () => import('@/layouts/StudentLayout.vue'),
    meta: { requiresAuth: true, role: 'STUDENT' },
    children: [
      {
        path: '',
        name: 'StudentDashboard',
        component: () => import('@/views/student/Dashboard.vue')
      },
      {
        path: 'courses',
        name: 'MyCourses',
        component: () => import('@/views/student/MyCourses.vue')
      },
      {
        path: 'assignments',
        name: 'MyAssignments',
        component: () => import('@/views/student/MyAssignments.vue')
      },
      {
        path: 'assignment/:id',
        name: 'DoAssignment',
        component: () => import('@/views/student/DoAssignment.vue')
      }
    ]
  },
  {
    path: '/teacher',
    component: () => import('@/layouts/TeacherLayout.vue'),
    meta: { requiresAuth: true, role: 'TEACHER' },
    children: [
      {
        path: '',
        name: 'TeacherDashboard',
        component: () => import('@/views/teacher/Dashboard.vue')
      },
      {
        path: 'courses',
        name: 'TeacherCourses',
        component: () => import('@/views/teacher/CourseManage.vue')
      },
      {
        path: 'course/:id/edit',
        name: 'CourseEdit',
        component: () => import('@/views/teacher/CourseEdit.vue')
      },
      {
        path: 'course/:id/content',
        name: 'CourseContent',
        component: () => import('@/views/teacher/CourseContent.vue')
      },
      {
        path: 'assignments',
        name: 'AllAssignments',
        component: () => import('@/views/teacher/AssignmentManage.vue')
      },
      {
        path: 'course/:id/assignments',
        name: 'CourseAssignments',
        component: () => import('@/views/teacher/AssignmentManage.vue')
      },
      {
        path: 'course/:id/students',
        name: 'CourseStudents',
        component: () => import('@/views/teacher/StudentList.vue')
      },
      {
        path: 'assignment/:id/grade',
        name: 'SubmissionGrade',
        component: () => import('@/views/teacher/SubmissionGrade.vue')
      },
      {
        path: 'assignment/:id/questions',
        name: 'QuestionManage',
        component: () => import('@/views/teacher/QuestionManage.vue')
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue')
      },
      {
        path: 'teachers',
        name: 'TeacherAudit',
        component: () => import('@/views/admin/TeacherAudit.vue')
      },
      {
        path: 'courses',
        name: 'CourseAudit',
        component: () => import('@/views/admin/CourseAudit.vue')
      },
      {
        path: 'categories',
        name: 'CategoryManage',
        component: () => import('@/views/admin/CategoryManage.vue')
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/admin/Statistics.vue')
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/admin/SystemSettings.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.role && userStore.user?.role !== to.meta.role) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
