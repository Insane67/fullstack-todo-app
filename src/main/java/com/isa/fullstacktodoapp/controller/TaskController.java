package com.isa.fullstacktodoapp.controller;

import com.isa.fullstacktodoapp.model.Task;
import com.isa.fullstacktodoapp.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Controller
public class TaskController {

    @Autowired
    private TaskService taskService;


    @GetMapping("/dashboard")
    public String dashboard(Model model){

        List<Task> todayTasks = taskService.getTodayTasksForCurrentUser();
        model.addAttribute("todayTasks",todayTasks);

        List<Task> allTasks = taskService.getAllTasksForCurrentUser();
        sortTasksByDueDate(allTasks);
        model.addAttribute("allTasks",allTasks);

        LocalDateTime localDateTime = LocalDateTime.now();
        String formattedDate = DateTimeFormatter.ofPattern("MM/dd/yyyy").format(localDateTime);
        model.addAttribute("serverTime",formattedDate);

        model.addAttribute("completedCount",taskService.countByCompleted(true));
        model.addAttribute("pendingCount",taskService.countByCompleted(false));

        return "dashboard";

    }

    // Bu method içinde yapılanı tam anlamadım
    private void sortTasksByDueDate(List<Task> tasks) {
        Collections.sort(tasks, new Comparator<Task>() {
            @Override
            public int compare(Task task1, Task task2) {
                // 1. Durum: İki task'ın da bitiş tarihi null ise
                if (task1.getDueDate() == null && task2.getDueDate() == null) {
                    return 0;  // Eşit kabul et
                }

                // 2. Durum: İlk task'ın bitiş tarihi null ise
                if (task1.getDueDate() == null) {
                    return 1;  // task1'i sona at
                }

                // 3. Durum: İkinci task'ın bitiş tarihi null ise
                if (task2.getDueDate() == null) {
                    return -1;  // task2'yi sona at
                }

                // 4. Durum: İki tarih de var ise normal karşılaştır
                return task1.getDueDate().compareTo(task2.getDueDate());
            }
        });
    }

    @GetMapping("/addtask")
    public String addTask(Model model){
        model.addAttribute("task",new Task());
        return "addtask";
    }

    @PostMapping("/addtask")
    public String saveTask(@ModelAttribute("task") Task task, Model model, RedirectAttributes redirectAttributes){

        try{
            taskService.saveTask(task);
            redirectAttributes.addFlashAttribute("successMessage","Task added successfully!");
            return "redirect:/dashboard";

        }catch (Exception e){
            model.addAttribute("task",new Task());
            redirectAttributes.addFlashAttribute("errorMessage","Failed to add task. Please try again.");
            return "redirect:/addtask";
        }


    }

    @PostMapping("/task/markDone")
    public String markTaskAsDone(@RequestParam("taskId") Long taskId, RedirectAttributes redirectAttributes){

        boolean isMarkedDone = taskService.markTaskAsDone(taskId);

        if (isMarkedDone){
            redirectAttributes.addFlashAttribute("successMessage","Task marked as done!");
        }else {
            redirectAttributes.addFlashAttribute("errorMessage","Failed to mark task as done. You may not have permission.");

        }

        return "redirect:/dashboard";

    }

    @PostMapping("/task/viewtask")
    public String viewTask(@RequestParam("taskId") Long taskId, Model model,RedirectAttributes redirectAttributes){

        if(taskId == null){
            redirectAttributes.addFlashAttribute("errorMessage","Invalid attempt to view task.");
            return "redirect:/dashboard";
        }

        Task task = taskService.getTaskByIdAny(taskId);

        if (task != null){
            model.addAttribute("task",task);
        } else {
            model.addAttribute("error","No task to display.");
        }

        return "viewtask";


    }

    @PostMapping("/task/edittask")
    public String editTaskForm(@RequestParam("taskId") Long taskId, Model model){

        Task task = taskService.getTaskById(taskId);

        if (task != null){
            model.addAttribute("task",task);
        } else {
            model.addAttribute("error","No task to display.");
        }

        return "edittask";

    }

    @PostMapping("/updatetask")
    public String updateTask(@ModelAttribute("task") Task task, RedirectAttributes redirectAttributes){

        try {
            taskService.updateTaskForUser(task);
            redirectAttributes.addFlashAttribute("successMessage","Task updated successfully!");
            return "redirect:/dashboard";
        }catch (Exception e){
            System.out.println("Error: "+e);
            redirectAttributes.addFlashAttribute("errorMessage","Failed to update task. Please try again.");
            return "redirect:/edittask";

        }

    }

    @PostMapping("/task/delete")
    public String deleteTask(@RequestParam("taskId") Long taskId, RedirectAttributes redirectAttributes){

        Task task = taskService.getTaskByIdAny(taskId);

        if (task != null){
            if (taskService.deleteTask(task)){
                redirectAttributes.addFlashAttribute("successMessage","Task deleted successfully.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage","Task cannot be deleted by user.");
            }
        }else{
            redirectAttributes.addFlashAttribute("errorMessage","Task not found");
        }

        return "redirect:/dashboard";

    }

}
