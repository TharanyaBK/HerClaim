// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract ClaimVerifier {
    mapping(uint256 => string) public claims;

    function addClaim(uint256 id, string memory hash) public {
        claims[id] = hash;
    }

    function verify(uint256 id, string memory hash) public view returns (bool) {
        return keccak256(bytes(claims[id])) == keccak256(bytes(hash));
    }
}