package ra.edu.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ra.edu.model.entity.Room;
import ra.edu.service.RoomService;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rooms")
public class RoomController {
    @Autowired
    private RoomService roomService;
    @Autowired
    private Cloudinary cloudinary;

    @GetMapping
    public String roomList(Model model){
        List<Room> all = roomService.findAll();
        model.addAttribute("rooms",all);
        return "roomList";
    }

    @GetMapping("/add")
    public String addRoom(Model model){
        Room room = new Room();
        model.addAttribute("room",room);
        return "addRoom";
    }

    @PostMapping("/add")
    public String doAddRoom(@Valid @ModelAttribute("room") Room room, BindingResult result, @RequestParam("imgUrl") MultipartFile img, Model model) {
        if(result.hasErrors()){
            model.addAttribute("room",room);
            return "addRoom";
        }
        //Thuc hien upload
        if(img!=null && !img.isEmpty()){
            try {
                Map upload = cloudinary.uploader().upload(img.getBytes(), ObjectUtils.emptyMap());
                room.setImage(upload.get("secure_url").toString());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        boolean bl = roomService.save(room);
        if(bl){
            return "redirect:/rooms";
        }else{
            model.addAttribute("err","Add room failed!");
            model.addAttribute("room",room);
            return "addRoom";
        }
    }
}
