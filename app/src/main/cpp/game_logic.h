//
// Created by tanvir on 8/29/25.
//

#ifndef DOTS_AND_BOXES_GAME_LOGIC_H
#define DOTS_AND_BOXES_GAME_LOGIC_H

#include <jni.h>
#include <vector>
#include <random>

static int gridSize = 0;
static std::vector<std::vector<bool>> hLines;
static std::vector<std::vector<bool>> vLines;
static std::vector<std::vector<int>> boxes; // 0 = empty, 1 = Player1, 2 = Player2
static int currentPlayer = 1;

extern "C" JNIEXPORT void JNICALL
Java_com_example_dotsandboxes_GameLogic_initGame(JNIEnv* env, jobject thiz, jint size) {
    gridSize = size;
    hLines.assign(gridSize, std::vector<bool>(gridSize - 1, false));
    vLines.assign(gridSize - 1, std::vector<bool>(gridSize, false));
    boxes.assign(gridSize - 1, std::vector<int>(gridSize - 1, 0));
    currentPlayer = 1;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_dotsandboxes_GameLogic_getCurrentPlayer(JNIEnv* env, jobject thiz) {
    return currentPlayer;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_dotsandboxes_GameLogic_drawLine(JNIEnv* env, jobject thiz,
                                                 jint row, jint col, jboolean horizontal) {
    bool scored = false;

    if (horizontal) {
        if (hLines[row][col]) return 0; // already drawn
        hLines[row][col] = true;

        // Check boxes above/below
        if (row > 0 &&
            hLines[row - 1][col] &&
            vLines[row - 1][col] &&
            vLines[row - 1][col + 1]) {
            boxes[row - 1][col] = currentPlayer;
            scored = true;
        }
        if (row < gridSize - 1 &&
            hLines[row + 1][col] &&
            vLines[row][col] &&
            vLines[row][col + 1]) {
            boxes[row][col] = currentPlayer;
            scored = true;
        }
    } else {
        if (vLines[row][col]) return 0; // already drawn
        vLines[row][col] = true;

        // Check boxes left/right
        if (col > 0 &&
            vLines[row][col - 1] &&
            hLines[row][col - 1] &&
            hLines[row + 1][col - 1]) {
            boxes[row][col - 1] = currentPlayer;
            scored = true;
        }
        if (col < gridSize - 1 &&
            vLines[row][col + 1] &&
            hLines[row][col] &&
            hLines[row + 1][col]) {
            boxes[row][col] = currentPlayer;
            scored = true;
        }
    }

    if (!scored) {
        currentPlayer = (currentPlayer == 1 ? 2 : 1);
    }

    return currentPlayer;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_example_dotsandboxes_GameLogic_getBoxOwner(JNIEnv* env, jobject thiz,
                                                    jint row, jint col) {
    return boxes[row][col];
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_dotsandboxes_GameLogic_getHorizontalLine(JNIEnv* env, jobject thiz,
                                                          jint row, jint col) {
    return hLines[row][col];
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_dotsandboxes_GameLogic_getVerticalLine(JNIEnv* env, jobject thiz,
                                                        jint row, jint col) {
    return vLines[row][col];
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_dotsandboxes_GameLogic_isGameOver(JNIEnv* env, jobject thiz) {
    for (int i = 0; i < gridSize - 1; ++i) {
        for (int j = 0; j < gridSize - 1; ++j) {
            if (boxes[i][j] == 0) {
                return JNI_FALSE;
            }
        }
    }
    return JNI_TRUE;
}

extern "C" JNIEXPORT jintArray JNICALL
Java_com_example_dotsandboxes_GameLogic_getScores(JNIEnv* env, jobject thiz) {
    jintArray scores = env->NewIntArray(2);
    jint* scores_ptr = env->GetIntArrayElements(scores, nullptr);
    scores_ptr[0] = 0;
    scores_ptr[1] = 0;
    for (int i = 0; i < gridSize - 1; ++i) {
        for (int j = 0; j < gridSize - 1; ++j) {
            if (boxes[i][j] == 1) {
                scores_ptr[0]++;
            } else if (boxes[i][j] == 2) {
                scores_ptr[1]++;
            }
        }
    }
    env->ReleaseIntArrayElements(scores, scores_ptr, 0);
    return scores;
}

int countSides(int r, int c) {
    int sides = 0;
    if (hLines[r][c]) sides++;
    if (hLines[r + 1][c]) sides++;
    if (vLines[r][c]) sides++;
    if (vLines[r][c + 1]) sides++;
    return sides;
}

extern "C" JNIEXPORT jintArray JNICALL
Java_com_example_dotsandboxes_GameLogic_findBestMove(JNIEnv *env, jobject thiz) {
    std::vector<std::vector<int>> good_moves;
    std::vector<std::vector<int>> safe_moves;
    std::vector<std::vector<int>> sacrifice_moves;

    // Horizontal lines
    for (int i = 0; i < gridSize; ++i) {
        for (int j = 0; j < gridSize - 1; ++j) {
            if (!hLines[i][j]) {
                bool completes_box = false;
                if (i > 0 && countSides(i - 1, j) == 3) completes_box = true;
                if (i < gridSize - 1 && countSides(i, j) == 3) completes_box = true;

                if (completes_box) {
                    good_moves.push_back({i, j, 1});
                } else {
                    bool is_safe = true;
                    if (i > 0 && countSides(i - 1, j) == 2) is_safe = false;
                    if (i < gridSize - 1 && countSides(i, j) == 2) is_safe = false;
                    if (is_safe) {
                        safe_moves.push_back({i, j, 1});
                    } else {
                        sacrifice_moves.push_back({i, j, 1});
                    }
                }
            }
        }
    }

    // Vertical lines
    for (int i = 0; i < gridSize - 1; ++i) {
        for (int j = 0; j < gridSize; ++j) {
            if (!vLines[i][j]) {
                bool completes_box = false;
                if (j > 0 && countSides(i, j - 1) == 3) completes_box = true;
                if (j < gridSize - 1 && countSides(i, j) == 3) completes_box = true;

                if (completes_box) {
                    good_moves.push_back({i, j, 0});
                } else {
                    bool is_safe = true;
                    if (j > 0 && countSides(i, j - 1) == 2) is_safe = false;
                    if (j < gridSize - 1 && countSides(i, j) == 2) is_safe = false;
                    if (is_safe) {
                        safe_moves.push_back({i, j, 0});
                    } else {
                        sacrifice_moves.push_back({i, j, 0});
                    }
                }
            }
        }
    }

    std::vector<int> best_move;
    if (!good_moves.empty()) {
        best_move = good_moves[rand() % good_moves.size()];
    } else if (!safe_moves.empty()) {
        best_move = safe_moves[rand() % safe_moves.size()];
    } else if (!sacrifice_moves.empty()) {
        best_move = sacrifice_moves[rand() % sacrifice_moves.size()];
    }

    jintArray result = env->NewIntArray(3);
    if (!best_move.empty()) {
        env->SetIntArrayRegion(result, 0, 3, best_move.data());
    }
    return result;
}

#endif //DOTS_AND_BOXES_GAME_LOGIC_H