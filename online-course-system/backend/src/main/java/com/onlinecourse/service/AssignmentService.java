package com.onlinecourse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.onlinecourse.common.PageResult;
import com.onlinecourse.entity.Assignment;
import com.onlinecourse.entity.Question;
import com.onlinecourse.entity.Submission;
import com.onlinecourse.mapper.AssignmentMapper;
import com.onlinecourse.mapper.QuestionMapper;
import com.onlinecourse.mapper.SubmissionMapper;
import com.onlinecourse.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentService extends ServiceImpl<AssignmentMapper, Assignment> {

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    @Transactional
    public Long createAssignment(Long courseId, String title, String description, String type,
                                  Integer totalScore, LocalDateTime startTime, LocalDateTime deadline, Integer duration) {
        Assignment assignment = new Assignment();
        assignment.setCourseId(courseId);
        assignment.setTitle(title);
        assignment.setDescription(description);
        assignment.setType(type);
        assignment.setTotalScore(totalScore);
        assignment.setStartTime(startTime);
        assignment.setDeadline(deadline);
        assignment.setDuration(duration);
        this.save(assignment);
        return assignment.getId();
    }

    public List<Assignment> getCourseAssignments(Long courseId) {
        return this.list(new LambdaQueryWrapper<Assignment>()
                .eq(Assignment::getCourseId, courseId)
                .orderByDesc(Assignment::getCreateTime));
    }

    public Assignment getAssignmentDetail(Long id) {
        return this.getById(id);
    }

    public List<Question> getAssignmentQuestions(Long assignmentId) {
        return questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .eq(Question::getAssignmentId, assignmentId)
                .orderByAsc(Question::getSortOrder));
    }

    public void addQuestion(Long assignmentId, String type, String content, 
                           String options, String answer, Integer score, Integer sortOrder) {
        Question question = new Question();
        question.setAssignmentId(assignmentId);
        question.setType(type);
        question.setContent(content);
        question.setOptions(options);
        question.setAnswer(answer);
        question.setScore(score);
        question.setSortOrder(sortOrder);
        questionMapper.insert(question);
    }

    @Transactional
    public void submitAssignment(Long assignmentId, String answers) {
        Long studentId = SecurityUtils.getCurrentUserId();
        
        // 检查是否已提交
        if (submissionMapper.selectCount(new LambdaQueryWrapper<Submission>()
                .eq(Submission::getAssignmentId, assignmentId)
                .eq(Submission::getStudentId, studentId)) > 0) {
            throw new RuntimeException("您已提交过此作业");
        }

        Assignment assignment = this.getById(assignmentId);
        if (assignment == null) {
            throw new RuntimeException("作业不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (assignment.getDeadline() != null && now.isAfter(assignment.getDeadline())) {
            throw new RuntimeException("作业已截止");
        }

        Submission submission = new Submission();
        submission.setAssignmentId(assignmentId);
        submission.setStudentId(studentId);
        submission.setAnswers(answers);
        submission.setStatus("SUBMITTED");
        submission.setSubmitTime(now);
        submissionMapper.insert(submission);
    }

    public PageResult<Submission> getAssignmentSubmissions(Long assignmentId, Integer page, Integer size) {
        Page<Submission> pageParam = new Page<>(page, size);
        Page<Submission> result = submissionMapper.selectPage(pageParam, 
                new LambdaQueryWrapper<Submission>()
                        .eq(Submission::getAssignmentId, assignmentId)
                        .orderByDesc(Submission::getSubmitTime));
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public Submission getMySubmission(Long assignmentId) {
        Long studentId = SecurityUtils.getCurrentUserId();
        return submissionMapper.selectOne(new LambdaQueryWrapper<Submission>()
                .eq(Submission::getAssignmentId, assignmentId)
                .eq(Submission::getStudentId, studentId));
    }

    public void gradeSubmission(Long submissionId, Integer score, String feedback) {
        Submission submission = submissionMapper.selectById(submissionId);
        if (submission == null) {
            throw new RuntimeException("提交记录不存在");
        }
        submission.setScore(score);
        submission.setFeedback(feedback);
        submission.setStatus("GRADED");
        submission.setGradeTime(LocalDateTime.now());
        submissionMapper.updateById(submission);
    }

    public void updateQuestion(Long questionId, String type, String content, 
                               String options, String answer, Integer score) {
        Question question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new RuntimeException("题目不存在");
        }
        question.setType(type);
        question.setContent(content);
        question.setOptions(options);
        question.setAnswer(answer);
        question.setScore(score);
        questionMapper.updateById(question);
    }

    public void deleteQuestion(Long questionId) {
        questionMapper.deleteById(questionId);
    }
}
