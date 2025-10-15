package com.demo.attendance_web

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import java.security.Principal

@Controller
class HomeController {

    @GetMapping("/")
    fun index(model: Model, principal: Principal?): String {
        // expose a simple authenticated flag and username to the Thymeleaf template
        if (principal != null) {
            model.addAttribute("authenticated", true)
            model.addAttribute("username", principal.name)
        } else {
            model.addAttribute("authenticated", false)
        }
        return "home/index"
    }

    @GetMapping("/about")
    fun about(): String {
        return "home/about"
    }

}