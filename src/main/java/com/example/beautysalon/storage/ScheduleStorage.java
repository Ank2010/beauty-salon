package com.example.beautysalon.storage;

import com.example.beautysalon.model.Schedule;
import com.example.beautysalon.model.ScheduleKey;

import java.util.List;

public interface ScheduleStorage {

    void addSchedule(Schedule schedule);

    Schedule findScheduleByKey(ScheduleKey key);

    boolean removeSchedule(ScheduleKey key);

    List<Schedule> getAllSchedules();
}
