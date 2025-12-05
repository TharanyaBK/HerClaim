async function main() {
  const ClaimVerifier = await ethers.getContractFactory("ClaimVerifier");
  const verifier = await ClaimVerifier.deploy();
  await verifier.waitForDeployment();
  console.log("Deployed to:", verifier.target);
}
main();