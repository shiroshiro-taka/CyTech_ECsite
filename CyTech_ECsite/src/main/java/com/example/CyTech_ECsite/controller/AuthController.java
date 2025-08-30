package com.example.CyTech_ECsite.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.CyTech_ECsite.form.UserRegistrationForm;
import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.repository.UserRepository;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ログインページを表示する
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationForm", new UserRegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("registrationForm") UserRegistrationForm form,
                               RedirectAttributes redirectAttributes) {

        // パスワードと確認用パスワードの一致チェック
        if (!form.isPasswordConfirmed()) {
            redirectAttributes.addFlashAttribute("errorMessage", "パスワードと確認用パスワードが一致しません。");
            return "redirect:/register";
        }

        // 既に存在するユーザー名かチェック
        if (userRepository.findByUserName(form.getUsername()).isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "そのユーザー名は既に使用されています。");
            return "redirect:/register";
        }

        // 新しいユーザーエンティティを作成
        User user = new User();
        user.setUserName(form.getUsername());
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword())); // パスワードをハッシュ化
        user.setRole("ROLE_USER");

        userRepository.save(user);

        // 登録成功メッセージをログイン画面へ渡す
        redirectAttributes.addFlashAttribute("successMessage", "ユーザー登録が完了しました。ログインしてください。");
        return "redirect:/login";
    }
}
