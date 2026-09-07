package com.example.teamflow.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

// Spring Security 標準の UserDetails に、ユーザーの id を足したもの。
// 標準が持つのは loginId だけだが、監査カラム updated_by は user_id を必要とする。
// 認証が成立する時点（UserDetailsServiceImpl）で id を載せておけば、
// 監査のたびに DB を引き直さずに済む（引くと無限再帰する。AuditorAwareImpl 参照）。
// 認証の振る舞い自体は標準のままでよいので、UserDetails を自前実装せず User を継承している。
public class LoginUser extends User {

    private final Long id;

    public LoginUser(Long id, String username, String password,
                     Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
