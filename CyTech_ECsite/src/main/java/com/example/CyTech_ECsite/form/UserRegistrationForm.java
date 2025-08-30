package com.example.CyTech_ECsite.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationForm {

    @NotBlank(message = "ユーザー名は必須です。")
    private String username;

    @NotBlank(message = "メールアドレスは必須です。")
    @Email(message = "メールアドレスの形式が正しくありません。")
    private String email;

    @NotBlank(message = "パスワードは必須です。")
    @Size(min = 8, message = "パスワードは8桁以上で入力してください。")
    // @Pattern(regexp = "^[a-zA-Z0-9]*$", message = "パスワードは半角英数字で入力してください。")
    private String password;

    @NotBlank(message = "確認用パスワードは必須です。")
    private String passwordConfirmation;

    public boolean isPasswordConfirmed() {
        return password != null && password.equals(passwordConfirmation);
    }
}