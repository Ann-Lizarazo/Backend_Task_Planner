package com.taskplanner.backend.task;

import com.taskplanner.backend.config.CorsConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import({CorsConfig.class, TaskControllerTest.TestServices.class})
@TestPropertySource(properties = {
        "app.cors.allowed-origins=http://localhost:5500,http://127.0.0.1:5500"
})
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskService taskService;

    @BeforeEach
    void clearTasks() {
        ((MemoryTaskService) taskService).clear();
    }

    @Test
    void getTasksReturnsSavedTasks() throws Exception {
        Task task = new Task("Leer", "Capítulo uno", LocalDate.parse("2026-12-20"), "PENDING");
        task.setId(4L);
        ((MemoryTaskService) taskService).add(task);

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(4))
                .andExpect(jsonPath("$[0].name").value("Leer"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void postCreatesAValidTask() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Leer",
                                  "description":"Capítulo uno",
                                  "dueDate":"2026-12-20",
                                  "status":"PENDING"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/4"))
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    void postRejectsAnInvalidTask() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"   ",
                                  "description":"",
                                  "dueDate":"2026-12-20",
                                  "status":"WAITING"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void putUpdatesAnExistingTask() throws Exception {
        Task task = new Task("Escribir", "Borrador", LocalDate.parse("2026-12-22"), "DONE");
        task.setId(4L);
        ((MemoryTaskService) taskService).add(task);

        mockMvc.perform(put("/api/tasks/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Escribir",
                                  "description":"Borrador",
                                  "dueDate":"2026-12-22",
                                  "status":"DONE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void deleteRemovesAnExistingTask() throws Exception {
        Task task = new Task("Borrar", "Prueba", LocalDate.parse("2026-12-20"), "PENDING");
        task.setId(4L);
        ((MemoryTaskService) taskService).add(task);

        mockMvc.perform(delete("/api/tasks/4"))
                .andExpect(status().isNoContent());
    }

    @Test
    void corsAllowsTheFrontendOrigin() throws Exception {
        mockMvc.perform(options("/api/tasks")
                        .header("Origin", "http://127.0.0.1:5500")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "http://127.0.0.1:5500"
                ));
    }

    @TestConfiguration
    static class TestServices {

        @Bean
        TaskService taskService() {
            return new MemoryTaskService();
        }
    }

    static class MemoryTaskService extends TaskService {

        private final List<Task> tasks = new ArrayList<>();
        private long nextId = 3;

        MemoryTaskService() {
            super(null);
        }

        void add(Task task) {
            tasks.add(task);
            if (task.getId() != null && task.getId() > nextId) {
                nextId = task.getId();
            }
        }

        void clear() {
            tasks.clear();
            nextId = 3;
        }

        @Override
        public List<Task> findAll() {
            return tasks;
        }

        @Override
        public Task create(TaskRequest request) {
            Task task = new Task(
                    request.name(),
                    request.description(),
                    request.dueDate(),
                    request.status()
            );
            task.setId(++nextId);
            tasks.add(task);
            return task;
        }

        @Override
        public Optional<Task> update(Long id, TaskRequest request) {
            for (Task task : tasks) {
                if (task.getId().equals(id)) {
                    task.setName(request.name());
                    task.setDescription(request.description());
                    task.setDueDate(request.dueDate());
                    task.setStatus(request.status());
                    return Optional.of(task);
                }
            }
            return Optional.empty();
        }

        @Override
        public boolean delete(Long id) {
            return tasks.removeIf(task -> task.getId().equals(id));
        }
    }
}
