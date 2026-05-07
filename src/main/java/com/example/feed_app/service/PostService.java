package com.example.feed_app.service;

import com.example.feed_app.domain.Member;
import com.example.feed_app.domain.Post;
import com.example.feed_app.dto.PostCreateRequest;
import com.example.feed_app.dto.PostResponse;
import com.example.feed_app.dto.PostUpdateRequest;
import com.example.feed_app.exception.CustomException;
import com.example.feed_app.exception.ErrorCode;
import com.example.feed_app.exception.PostNotFoundException;
import com.example.feed_app.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final MemberService memberService;

    public PostResponse createPost(PostCreateRequest request) {
        validateContent(request.getContent());

        Member member = memberService.findMemberById(request.getWriterId());

        Post post = Post.create(member, request.getContent());
        Post savedPost = postRepository.save(post);

        return PostResponse.from(savedPost);
    }

    public PostResponse getPost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(PostNotFoundException::new);

        return PostResponse.from(post);
    }

    public List<PostResponse> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(PostResponse::from)
                .toList();
    }

    public PostResponse updatePost(Long postId, PostUpdateRequest request) {
        validateContent(request.getContent());

        Post post = postRepository.findById(postId)
                .orElseThrow(PostNotFoundException::new);

        post.updateContent(request.getContent());
        Post savedPost = postRepository.save(post);

        return PostResponse.from(savedPost);
    }

    public void deletePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(PostNotFoundException::new);

        postRepository.delete(post);
    }

    private void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new CustomException(ErrorCode.INVALID_POST_CONTENT);
        }
    }
}