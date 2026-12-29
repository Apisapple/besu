/*
 * Copyright contributors to Hyperledger Besu.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.hyperledger.besu.evm.operation;

import static org.assertj.core.api.Assertions.assertThat;

import org.hyperledger.besu.evm.frame.BlockValues;
import org.hyperledger.besu.evm.frame.MessageFrame;
import org.hyperledger.besu.evm.gascalculator.FrontierGasCalculator;
import org.hyperledger.besu.evm.gascalculator.LondonGasCalculator;
import org.hyperledger.besu.evm.testutils.TestMessageFrameBuilder;
import org.hyperledger.besu.evm.tracing.TracedStack;
import org.hyperledger.besu.evm.v2.operation.DifficultyOperationV2;
import org.hyperledger.besu.evm.v2.operation.PrevRanDaoOperationV2;
import org.hyperledger.besu.evm.v2.testutils.TestMessageFrameBuilderV2;

import java.util.stream.Stream;

import org.apache.tuweni.bytes.Bytes32;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BlockValueOperationTest {
  static Stream<Arguments> blockValueOperations() {
    final var frontier = new FrontierGasCalculator();
    final var london = new LondonGasCalculator();
    return Stream.of(
        Arguments.of(new DifficultyOperation(frontier), new DifficultyOperationV2(frontier)),
        Arguments.of(new PrevRanDaoOperation(london), new PrevRanDaoOperationV2(london)));
  }

  @ParameterizedTest
  @MethodSource("blockValueOperations")
  void pushesZeroWhenBlockValueIsMissing(final Operation v1, final Operation v2) {
    final BlockValues blockValues = new BlockValues() {};
    final MessageFrame frameV1 = new TestMessageFrameBuilder().blockValues(blockValues).build();
    final MessageFrame frameV2 = new TestMessageFrameBuilderV2().blockValues(blockValues).build();

    try {
      assertThat(v1.execute(frameV1, null).getHaltReason()).isNull();
      assertThat(v2.execute(frameV2, null).getHaltReason()).isNull();
      assertThat(TracedStack.item(frameV1, 0)).isEqualTo(Bytes32.ZERO);
      assertThat(TracedStack.item(frameV2, 0)).isEqualTo(Bytes32.ZERO);
    } finally {
      frameV2.releaseStackV2();
    }
  }
}
