package app.recycle.domain.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SignUpType {
    NORMAL("일반 회원가입"),
    SOCIAL("소셜 로그인 회원가입"),
    KAKAO("카카오 로그인"),
    NAVER("네이버 로그인"),
    GOOGLE("구글 로그인");

    private final String desc;
}
