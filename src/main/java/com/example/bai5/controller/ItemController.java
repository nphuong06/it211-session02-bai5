package com.example.bai5.controller;

import com.example.bai5.exceptions.InvalidWishException;
import com.example.bai5.exceptions.WishLimitExceededException;
import com.example.bai5.model.dto.response.ApiDataResponse;
import com.example.bai5.model.entity.Item;
import com.example.bai5.model.entity.WishHistory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ItemController {
    private List<Item> items = new ArrayList<>();
    private List<WishHistory> histories = new ArrayList<>();
    private static int remainingWishes = 3;

    // Kiểm tra số lượng điều ước
    private void checkWishLimit() {
        if (remainingWishes <= 0) {
            histories.add(
                    new WishHistory(
                            "FORBIDDEN",
                            "Thần đèn đã hết lượt ước!"
                    )
            );
            throw new WishLimitExceededException(
                    "Thần đèn đã hết lượt ước!"
            );
        }
        remainingWishes--;
    }

    // Điều uớc 1: tạo item
    @PostMapping("/add-item")
    public ResponseEntity<ApiDataResponse<Item>> addItem(@RequestBody Item item) {
        checkWishLimit();
        if (item.getName().isBlank()) {
            histories.add(
                    new WishHistory(
                            "CREATE_ITEM",
                            "FAILED"
                    )
            );
            throw new InvalidWishException("Tên không được để trống");
        }
        item.setStatus("NEW");
        items.add(item);
        histories.add(
                new WishHistory(
                        "CREATE_ITEM",
                        "SUCCESS"
                )
        );
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Tạo item thành công",
                item,
                HttpStatus.CREATED
        ), HttpStatus.CREATED);
    }

    // Điều ước 2: Cập nhật trạng thái
    @PutMapping("/edit-item/{id}")
    public ResponseEntity<ApiDataResponse<Item>> updateItem(
            @PathVariable Long id,
            @RequestBody Item updatedItem
    ) {
        checkWishLimit();
        Item foundItem = items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (foundItem == null) {
            histories.add(
                    new WishHistory(
                            "UPDATE_ITEM",
                            "ITEM_NOT_FOUND"
                    )
            );
            return new ResponseEntity<>(
                    HttpStatus.NOT_FOUND
            );
        }
        foundItem.setStatus(updatedItem.getStatus());
        histories.add(
                new WishHistory(
                        "UPDATE_ITEM",
                        "SUCCESS"
                )
        );
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Cập nhật thành công",
                foundItem,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    // Điều ước 3: Nhận thông tin ngẫu nhiên
    @GetMapping("/random-fact")
    public ResponseEntity<ApiDataResponse<String>> randomFact() {
        checkWishLimit();
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Nhận thông tin thành công",
                "Thần đèn nói: Học Spring Boot giúp bạn xây dựng REST API rất mạnh!",
                HttpStatus.OK
        ), HttpStatus.OK);
    }
}
