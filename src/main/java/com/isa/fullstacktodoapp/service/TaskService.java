package com.isa.fullstacktodoapp.service;

import com.isa.fullstacktodoapp.model.Task;
import com.isa.fullstacktodoapp.model.User;
import com.isa.fullstacktodoapp.repository.TaskRepository;
import com.isa.fullstacktodoapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    public Task saveTask(Task task){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        task.setUser(user);
        task.setDateAdded(LocalDate.now());

        return taskRepository.save(task);

    }

    public List<Task> getTodayTasksForCurrentUser(){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        List<Task> taskListForToday = new ArrayList<>();

        taskListForToday = taskRepository.findByUserAndDueDateAndCompleted(user,LocalDate.now(),false);

        return taskListForToday;


    }

    public List<Task> getAllTasksForCurrentUser(){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        return taskRepository.findByUser(user);


    }

    public boolean markTaskAsDone(Long taskId){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        Task task = taskRepository.findByUserAndId(user, taskId);

        if(task != null && !task.isCompleted()){
            task.setCompleted(true);
            task.setCompletionDate(LocalDate.now());
            taskRepository.save(task);
            return true;
        }

        return false;


    }

    // Tamamlanmamış olmalı task
    public Task getTaskById(Long taskId){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        Task task = taskRepository.findByUserAndId(user, taskId);

        if(task!=null && !task.isCompleted()){
            return task;
        }

        return null;

    }

    // Tamamlanma durumuna bakılmaksızın alıyoruz
    public Task getTaskByIdAny(Long taskId){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        Task task = taskRepository.findByUserAndId(user, taskId);

        if(task!=null){
            return task;
        }

        return null;


    }

    public boolean updateTaskForUser(Task task){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        Task taskInDb = taskRepository.getById(task.getId());

        // Direkt task table dan task i id sine göre aldıktan sonra task in user ının username ile authenticated user ın username inin eşit olup olmadığını kontrol ediyoruz
        if (user!=null && !user.getUsername().equals(taskInDb.getUser().getUsername())){
            return false;
        }

        // user ve taskId ye göre task i alıp null değil ise client dan aldığımız ile güncelliyoruz
        Task existingTask = taskRepository.findByUserAndId(user, task.getId());
        if(existingTask!=null){
            existingTask.setTitle(task.getTitle());
            existingTask.setDescription(task.getDescription());
            existingTask.setPriority(task.getPriority());
            existingTask.setDueDate(task.getDueDate());
            existingTask.setType(task.getType());

            // task güncellenince eklenme tarihini de current date yapıyoruz
            existingTask.setDateAdded(LocalDate.now());

            Task taskUpdated = taskRepository.save(existingTask);

            if(taskUpdated!=null){
                return true;
            }
        }
        return false;

    }

    public boolean deleteTask(Task task){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);

        Task taskInDb = taskRepository.getById(task.getId());

        if(user != null &&  !user.getUsername().equals(taskInDb.getUser().getUsername())){
            return false;
        }

        Task existingTask = taskRepository.findByUserAndId(taskInDb.getUser(), task.getId());

        if(existingTask != null){
            taskRepository.delete(existingTask);
            return true;
        }

        return false;


    }

    // Bu method u anlamadım
    public int countByCompleted(boolean completedStatus) {
        return taskRepository.countByCompleted(completedStatus);
    }



}
