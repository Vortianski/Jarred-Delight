package xox.labvorty.jarred_delight.fabric;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import xox.labvorty.jarred_delight.data.jar.FluidContent;
import xox.labvorty.jarred_delight.data.jar.JarTank;

public class FabricJarFluidStorage extends SnapshotParticipant<FluidContent> implements SingleSlotStorage<FluidVariant> {
    private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;
    private final JarTank tank;

    public FabricJarFluidStorage(JarTank tank) {
        this.tank = tank;
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);

        if (!tank.isEmpty() && !resource.isOf(tank.getFluid())) {
            return 0;
        }

        int current = tank.isEmpty() ? 0 : tank.getAmount();
        int toFill = (int) Math.min(maxAmount / DROPLETS_PER_MB, tank.getCapacity() - current);
        if (toFill <= 0) {
            return 0;
        }

        updateSnapshots(transaction);
        tank.fill(resource.getFluid(), toFill, false);
        return toFill * DROPLETS_PER_MB;
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);

        if (tank.isEmpty() || !resource.isOf(tank.getFluid())) {
            return 0;
        }

        int toDrain = (int) Math.min(maxAmount / DROPLETS_PER_MB, tank.getAmount());
        if (toDrain <= 0) {
            return 0;
        }

        updateSnapshots(transaction);
        tank.drain(toDrain, false);
        return toDrain * DROPLETS_PER_MB;
    }

    @Override
    public boolean isResourceBlank() {
        return tank.isEmpty();
    }

    @Override
    public FluidVariant getResource() {
        return tank.isEmpty() ? FluidVariant.blank() : FluidVariant.of(tank.getFluid());
    }

    @Override
    public long getAmount() {
        return tank.isEmpty() ? 0 : tank.getAmount() * DROPLETS_PER_MB;
    }

    @Override
    public long getCapacity() {
        return tank.getCapacity() * DROPLETS_PER_MB;
    }

    @Override
    protected FluidContent createSnapshot() {
        return tank.getContent();
    }

    @Override
    protected void readSnapshot(FluidContent snapshot) {
        tank.setContent(snapshot);
    }
}