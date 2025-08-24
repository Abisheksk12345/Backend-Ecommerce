package Ecommercewebsitebackend.Ecommercewebsitebackend.service;

import Ecommercewebsitebackend.Ecommercewebsitebackend.io.ItemRequest;
import Ecommercewebsitebackend.Ecommercewebsitebackend.io.ItemResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

// Use 'interface' instead of 'class' for a service contract
public interface ItemService {

    ItemResponse add(ItemRequest request, MultipartFile file) throws IOException;

    List<ItemResponse> fetchItems();

    void deleteItem(String itemId);
}
