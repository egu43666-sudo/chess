package com.evan.chess;

import org.springframework.data.jpa.repository.JpaRepository;

// Reads and writes the games table. Spring writes the code for this interface.
interface GameRepository extends JpaRepository<GameRow, Integer> {
}
