package com.example.bt4.dto;

import java.util.List;

public record ProgressDto(int totalCompletedLessons, List<String> graduatedCourses) {}
