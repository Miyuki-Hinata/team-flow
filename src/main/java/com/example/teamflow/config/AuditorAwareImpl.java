package com.example.teamflow.config;

import com.example.teamflow.security.LoginUser;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

// 「いま実行しているのは誰か」を JPA の監査機能に伝える。
// BaseEntity の @LastModifiedBy が付いた updated_by は、保存のたびにここが返した値で埋まる。
// 以前はリクエストボディの updatedBy を使っていたが、それでは他人の user_id を送れてしまい、
// 監査情報を偽装できた。誰が更新したかはクライアントの申告ではなくサーバが決める。
@Component
public class AuditorAwareImpl implements AuditorAware<Long> {

    @Override
    public Optional<Long> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 認証前（ログイン時のリフレッシュトークン保存など）の保存もあるため、
        // 取れないときは空を返して updated_by は null のままにする。
        // 例外を投げると、監査情報が無いというだけで保存本体まで失敗してしまう。
        if (authentication == null) {
            return Optional.empty();
        }

        // updated_by は user_id だが、認証情報にあるのは loginId。
        // そのため UserDetails を自作の LoginUser に差し替えて id を持たせている。
        //
        // ここで UserRepository から引き直してはいけない。監査リスナーは flush の最中に動き、
        // JPA はクエリの直前にオートフラッシュするため、
        // flush → 監査 → クエリ → flush … と無限再帰して StackOverflowError になる
        // （ユーザーの論理削除で実際に発生。AuthControllerTest で検出した）。
        //
        // instanceof は匿名認証（principal が文字列）も弾くので、匿名判定は別途不要。
        if (authentication.getPrincipal() instanceof LoginUser loginUser) {
            return Optional.of(loginUser.getId());
        }

        return Optional.empty();
    }
}
