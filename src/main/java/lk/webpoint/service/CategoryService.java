package lk.webpoint.service;

import lk.webpoint.dto.CategoryDTO;
import lk.webpoint.dto.CustomerDTO;
import lk.webpoint.entity.Category;
import lk.webpoint.entity.Customer;
import lk.webpoint.repo.CategoryRepo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryService {
    private final CategoryRepo categoryRepo = new CategoryRepo();

    public boolean addCategory(CategoryDTO category) {
        Category entity = new Category();
        entity.setName(category.getName());
        try {
            return categoryRepo.saveCategory(entity);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<CategoryDTO> getAlCategory() throws SQLException, ClassNotFoundException {
        List<Category> categories = categoryRepo.findAll(); // assume this exists
        List<CategoryDTO> dtos = new ArrayList<>();
        for (Category c : categories) {
            dtos.add(new CategoryDTO(c.getId(), c.getName()));
        }
        return dtos;
    }

    public boolean deleteCategoryById(int id) {
        try {
            return categoryRepo.deleteById(id);
        } catch (Exception e) {
            return false;
        }
    }




}
