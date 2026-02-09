package com.example.todo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.todo.service.TodoService;
import lombok.RequiredArgsConstructor;

/**
 * ToDoアプリのControllerクラス
 * 画面遷移を管理するエンドポイントを定義
 */
@Controller
@RequestMapping("/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    /**
     * 一覧画面を表示
     * GET /todos でアクセス
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("todos", todoService.findAllOrderByCreatedAtDesc());
        return "todo/list";
    }

    /**
     * 新規作成画面を表示
     * GET /todos/new でアクセス
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        // 空のToDoオブジェクトをフォーム用にセット
        return "todo/form";
    }

    /**
     * フォームデータを受け取り確認画面へ
     * @RequestParam でフォームの各フィールドを個別に受け取る
     */
    @PostMapping("/confirm")
    public String confirm(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "priority", defaultValue = "3") Integer priority,
            Model model) {

        // 受け取ったデータをModelに格納
        model.addAttribute("title", title);
        model.addAttribute("description", description);
        model.addAttribute("priority", priority);

        return "todo/confirm";
    }

    /**
     * データ登録処理
     * POST /todos/create でアクセス
     */
    @PostMapping("/create")
    public String create(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "priority", defaultValue = "3") Integer priority,
            RedirectAttributes redirectAttributes) {

        todoService.create(title, description, priority);
        redirectAttributes.addFlashAttribute("message", "登録が完了しました");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/todos";
    }

    /**
     * 編集画面を表示
     * GET /todos/{id}/edit でアクセス
     */
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("todo", todoService.findById(id));
        return "todo/edit";
    }

    /**
     * 更新処理
     * POST /todos/{id}/update でアクセス
     */
    @PostMapping("/{id}/update")
    public String update(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "priority", defaultValue = "3") Integer priority,
            @RequestParam(value = "completed", defaultValue = "false") Boolean completed,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (title == null || title.isBlank()) {
            model.addAttribute("error", "タイトルは必須です");
            model.addAttribute("todo", new com.example.todo.model.Todo(
                    id, title, description, priority, completed, null, null));
            return "todo/edit";
        }

        try {
            todoService.update(id, title, description, priority, completed);
            redirectAttributes.addFlashAttribute("message", "更新が完了しました");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("message", "更新に失敗しました");
            redirectAttributes.addFlashAttribute("messageType", "danger");
        }
        return "redirect:/todos";
    }

    /**
     * 完了状態の切り替え
     * POST /todos/{id}/toggle でアクセス
     */
    @PostMapping("/{id}/toggle")
    public String toggleCompleted(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            todoService.toggleCompleted(id);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("message", "更新に失敗しました");
            redirectAttributes.addFlashAttribute("messageType", "danger");
        }
        return "redirect:/todos";
    }

    /**
     * 削除処理
     * POST /todos/{id}/delete でアクセス
     */
    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            todoService.delete(id);
            redirectAttributes.addFlashAttribute("message", "ToDoを削除しました");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("message", "削除に失敗しました");
            redirectAttributes.addFlashAttribute("messageType", "danger");
        }
        return "redirect:/todos";
    }

    /**
     * 詳細画面を表示
     * GET /todos/{id} でアクセス
     * @param id URLパスから取得するToDoのID
     */
    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model) {
        // IDに対応するToDoを取得してModelに追加
        return "todo/detail";
    }
}
