package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.onlinecourse.entity.*;
import com.onlinecourse.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    public Map<String, Object> getAdminDashboard() {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户统计
        stats.put("totalStudents", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "STUDENT")));
        stats.put("totalTeachers", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "TEACHER")));
        stats.put("pendingTeachers", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "TEACHER")
                .eq(User::getCertificationStatus, "PENDING")));
        
        // 课程统计
        stats.put("totalCourses", courseMapper.selectCount(null));
        stats.put("publishedCourses", courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, "PUBLISHED")));
        stats.put("pendingCourses", courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, "PENDING")));
        
        // 报名统计
        stats.put("totalEnrollments", enrollmentMapper.selectCount(null));
        
        return stats;
    }

    public Map<String, Object> getTeacherDashboard(Long teacherId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 课程数量
        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getTeacherId, teacherId));
        stats.put("totalCourses", courses.size());
        
        long publishedCount = courses.stream()
                .filter(c -> "PUBLISHED".equals(c.getStatus())).count();
        stats.put("publishedCourses", publishedCount);
        
        // 总报名人数
        int totalEnrollments = courses.stream()
                .mapToInt(Course::getEnrollCount).sum();
        stats.put("totalEnrollments", totalEnrollments);
        
        // 总收入
        BigDecimal totalIncome = BigDecimal.ZERO;
        for (Course course : courses) {
            long enrollCount = enrollmentMapper.selectCount(new LambdaQueryWrapper<Enrollment>()
                    .eq(Enrollment::getCourseId, course.getId())
                    .eq(Enrollment::getPaymentStatus, "PAID"));
            totalIncome = totalIncome.add(course.getPrice().multiply(BigDecimal.valueOf(enrollCount)));
        }
        stats.put("totalIncome", totalIncome);
        
        return stats;
    }

    public Map<String, Object> getCourseStatistics(Long courseId) {
        Map<String, Object> stats = new HashMap<>();
        
        Course course = courseMapper.selectById(courseId);
        if (course != null) {
            stats.put("enrollCount", course.getEnrollCount());
            stats.put("viewCount", course.getViewCount());
            
            // 完成率统计
            List<Enrollment> enrollments = enrollmentMapper.selectList(
                    new LambdaQueryWrapper<Enrollment>()
                            .eq(Enrollment::getCourseId, courseId));
            
            long completedCount = enrollments.stream()
                    .filter(e -> e.getProgress() != null && e.getProgress() >= 100)
                    .count();
            stats.put("completedCount", completedCount);
            stats.put("completionRate", enrollments.isEmpty() ? 0 : 
                    completedCount * 100 / enrollments.size());
            
            // 平均进度
            double avgProgress = enrollments.stream()
                    .mapToInt(e -> e.getProgress() != null ? e.getProgress() : 0)
                    .average().orElse(0);
            stats.put("averageProgress", Math.round(avgProgress));
        }
        
        return stats;
    }

    public Map<String, Object> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalCourses", courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, "PUBLISHED")));
        stats.put("totalEnrollments", enrollmentMapper.selectCount(null));
        
        // 计算总收入
        List<Enrollment> paidEnrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getPaymentStatus, "PAID"));
        BigDecimal totalIncome = BigDecimal.ZERO;
        for (Enrollment e : paidEnrollments) {
            totalIncome = totalIncome.add(e.getPaidAmount() != null ? e.getPaidAmount() : BigDecimal.ZERO);
        }
        stats.put("totalIncome", totalIncome);
        return stats;
    }

    public List<Map<String, Object>> getEnrollmentStats(String startDate, String endDate) {
        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getStatus, "PUBLISHED"));
        return courses.stream().map(course -> {
            Map<String, Object> stat = new HashMap<>();
            stat.put("courseId", course.getId());
            stat.put("courseTitle", course.getTitle());
            User teacher = userMapper.selectById(course.getTeacherId());
            stat.put("teacherName", teacher != null ? teacher.getRealName() : "");
            stat.put("enrollCount", course.getEnrollCount());
            
            List<Enrollment> enrollments = enrollmentMapper.selectList(
                    new LambdaQueryWrapper<Enrollment>()
                            .eq(Enrollment::getCourseId, course.getId())
                            .eq(Enrollment::getPaymentStatus, "PAID"));
            BigDecimal income = enrollments.stream()
                    .map(e -> e.getPaidAmount() != null ? e.getPaidAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stat.put("totalIncome", income);
            
            double avgProgress = enrollmentMapper.selectList(
                    new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getCourseId, course.getId()))
                    .stream().mapToInt(e -> e.getProgress() != null ? e.getProgress() : 0)
                    .average().orElse(0);
            stat.put("avgProgress", (int) avgProgress);
            return stat;
        }).toList();
    }

    public List<Map<String, Object>> getLearningStats() {
        List<User> students = userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, "STUDENT").last("LIMIT 100"));
        return students.stream().map(student -> {
            Map<String, Object> stat = new HashMap<>();
            stat.put("studentId", student.getId());
            stat.put("studentName", student.getRealName());
            
            List<Enrollment> enrollments = enrollmentMapper.selectList(
                    new LambdaQueryWrapper<Enrollment>().eq(Enrollment::getStudentId, student.getId()));
            stat.put("enrolledCourses", enrollments.size());
            stat.put("completedCourses", enrollments.stream()
                    .filter(e -> e.getProgress() != null && e.getProgress() >= 100).count());
            stat.put("avgProgress", (int) enrollments.stream()
                    .mapToInt(e -> e.getProgress() != null ? e.getProgress() : 0)
                    .average().orElse(0));
            stat.put("totalStudyTime", 0);
            
            List<Submission> submissions = submissionMapper.selectList(
                    new LambdaQueryWrapper<Submission>()
                            .eq(Submission::getStudentId, student.getId())
                            .eq(Submission::getStatus, "GRADED"));
            stat.put("avgScore", submissions.stream()
                    .mapToInt(s -> s.getScore() != null ? s.getScore() : 0)
                    .average().orElse(0));
            return stat;
        }).toList();
    }

    public Map<String, Object> getActivityStats() {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime weekStart = now.minusDays(7);
        LocalDateTime monthStart = now.minusDays(30);
        
        stats.put("todayLogins", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getLastLoginTime, todayStart)));
        stats.put("weeklyActive", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getLastLoginTime, weekStart)));
        stats.put("monthlyNewUsers", userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, monthStart)));
        return stats;
    }
}
