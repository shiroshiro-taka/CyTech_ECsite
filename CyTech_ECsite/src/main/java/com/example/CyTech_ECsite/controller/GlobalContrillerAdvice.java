package com.example.CyTech_ECsite.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.CyTech_ECsite.model.Category;
import com.example.CyTech_ECsite.repository.CategoryRepository;

/**
 * このクラスは、全コントローラーが実行される前に呼び出され、
 * 共通ヘッダーに表示するカテゴリデータをモデルに追加します。
 * これにより、どのページでも${categories}としてカテゴリリストが利用可能になります。
 */

@ControllerAdvice
public class GlobalContrillerAdvice {

	 // CategoryRepositoryをインジェクション（DI）します
    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * すべてのコントローラーに共通のモデル属性を追加します。
     * ここで返されるリストは"categories"という名前でモデルに追加されます。
     * @return データベースから取得したすべてのカテゴリのリスト
     */
    @ModelAttribute("categories")
    public List<Category> populateCategories() {
        return categoryRepository.findAll();
    }
}
