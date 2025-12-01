package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.User;
import com.SportsSpherePortal.Repository.UserRepository;
import com.razorpay.*;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WalletService {

    @Autowired
    private RazorpayClient razorpayClient;

    @Autowired
    private UserRepository userRepository;

    // -------------------- CREATE ORDER --------------------
    public String createOrder(Double amount) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount * 100); // amount in paise
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "order_rcpt_" + System.currentTimeMillis());

        Order order = razorpayClient.orders.create(orderRequest);
        return order.toString();
    }

    // -------------------- VERIFY PAYMENT & ADD MONEY --------------------
    public String verifyPayment(Long userId, Double amount) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) return "User not found";

        User user = optionalUser.get();


        user.setWalletBalance(user.getWalletBalance() + amount);
        userRepository.save(user);

        return "Wallet updated successfully. New balance: ₹" + user.getWalletBalance();
    }

    // -------------------- WITHDRAW MONEY --------------------
    public String withdrawMoney(Long userId, String password, Double amount) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) return "User not found";

        User user = optionalUser.get();

        if (!BCrypt.checkpw(password, user.getPassword())) {
            return "Invalid password";
        }

        if (user.getWalletBalance() < amount) {
            return "Insufficient wallet balance";
        }

        user.setWalletBalance(user.getWalletBalance() - amount);
        userRepository.save(user);

        return "Withdrawal successful. Remaining balance: ₹" + user.getWalletBalance();
    }
}
